package com.gerardnantel.grpc.message;

import static com.gerardnantel.grpc.message.MessageSchemaValidator.protobufNameFromTypeUrl;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.ProtoBufType;
import com.gerardnantel.grpc.field.RepeatedElementPolicy;
import com.google.protobuf.Descriptors.Descriptor;
import com.google.protobuf.Descriptors.FieldDescriptor;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Validates one Java message and protobuf descriptor pair within a shared message graph validation.
 */
final class MessageValidator {
    private final MessageValidatorFactory validatorFactory;
    private final MessageValidatorDependencies dependencies;
    private final MessageMetadata javaMessage;
    private final Descriptor protobufMessage;
    private final MessageValidation validation;

    MessageValidator(
            MessageValidatorFactory validatorFactory,
            MessageValidatorDependencies dependencies,
            MessageMetadata javaMessage,
            Descriptor protobufMessage,
            MessageValidation validation
    ) {
        this.validatorFactory = validatorFactory;
        this.dependencies = dependencies;
        this.javaMessage = javaMessage;
        this.protobufMessage = protobufMessage;
        this.validation = validation;
    }

    void validateRoot() {
        validateMessageName("Java type " + javaMessage.getRawType().getName());
        validate();
    }

    private void validateMessageName(String javaMessageLocation) {
        String expectedName = protobufNameFromTypeUrl(javaMessage.getTypeUrl());
        if (expectedName.equals(protobufMessage.getFullName())) {
            return;
        }
        validation.addMismatch(
                javaMessageLocation + " has protobuf name " + expectedName + " but protobuf descriptor is "
                        + protobufMessage.getFullName()
        );
    }

    private void validate() {
        if (validation.startValidatingMessagePair(javaMessage, protobufMessage)) {
            validateFields();
        }
    }

    private void validateFields() {
        Map<Integer, List<FieldMetadata>> javaFieldsByNumber = indexJavaFieldsByNumber();
        validateJavaFields(javaFieldsByNumber);
        reportUnmappedProtobufFields(javaFieldsByNumber);
    }

    private Map<Integer, List<FieldMetadata>> indexJavaFieldsByNumber() {
        Map<Integer, List<FieldMetadata>> fieldsByNumber = new LinkedHashMap<>();
        for (FieldMetadata field : javaMessage.getFields()) {
            fieldsByNumber.computeIfAbsent(field.getFieldNumber(), unused -> new ArrayList<>()).add(field);
        }
        return fieldsByNumber;
    }

    private void validateJavaFields(Map<Integer, List<FieldMetadata>> javaFieldsByNumber) {
        for (List<FieldMetadata> javaFieldsWithNumber : javaFieldsByNumber.values()) {
            validateJavaFieldsSharingNumber(javaFieldsWithNumber);
        }
    }

    private void validateJavaFieldsSharingNumber(List<FieldMetadata> javaFieldsWithNumber) {
        MessageFieldNumberValidator.validate(javaMessage, javaFieldsWithNumber, validation);
        for (FieldMetadata javaField : javaFieldsWithNumber) {
            validateJavaField(javaField);
        }
    }

    private void validateJavaField(FieldMetadata discoveredJavaField) {
        FieldMetadata javaField = javaMessage.getFieldMetadata(discoveredJavaField.getField());
        MessageFieldValidation fieldValidation = validation.forField(javaMessage, javaField);
        FieldDescriptor protobufField = protobufMessage.findFieldByNumber(javaField.getFieldNumber());
        if (protobufField == null) {
            reportMissingProtobufField(fieldValidation);
            return;
        }
        FieldMetadata validatedJavaField = dependencies
                .fieldValidatorFactory()
                .create(protobufField, fieldValidation)
                .validate();
        javaMessage.replaceValidatedField(javaField, validatedJavaField);
        validateNestedMessage(protobufField, validation.forField(javaMessage, validatedJavaField));
    }

    private void reportMissingProtobufField(MessageFieldValidation fieldValidation) {
        fieldValidation.addMismatch(
                "has no field #" + fieldValidation.javaField().getFieldNumber()
                        + " in protobuf descriptor " + protobufMessage.getFullName()
        );
    }

    private void validateNestedMessage(FieldDescriptor protobufField, MessageFieldValidation fieldValidation) {
        FieldMetadata javaField = fieldValidation.javaField();
        if (javaField.isAny()) {
            validateAny(protobufField, fieldValidation);
            return;
        }
        if (canValidateNestedMessage(javaField, protobufField)) {
            validateRegisteredMessage(
                    protobufField.getMessageType(),
                    !protobufField.isMapField(),
                    fieldValidation
            );
        }
    }

    private void validateAny(FieldDescriptor protobufField, MessageFieldValidation fieldValidation) {
        Descriptor payloadDescriptor = dependencies
                .anyValidatorFactory()
                .create(protobufField, fieldValidation)
                .validate();
        if (payloadDescriptor != null) {
            validateRegisteredMessage(payloadDescriptor, true, fieldValidation);
        }
    }

    private void validateRegisteredMessage(
            Descriptor nestedProtobufMessage,
            boolean shouldValidateMessageName,
            MessageFieldValidation fieldValidation
    ) {
        FieldMetadata javaField = fieldValidation.javaField();
        MessageMetadata nestedMetadata = dependencies
                .metadataRegistry()
                .getForType(javaField.getEffectiveResolvedType());
        if (nestedMetadata == null) {
            reportMissingMetadata(nestedProtobufMessage, fieldValidation);
            return;
        }
        MessageValidator nestedValidator = validatorFactory.create(nestedMetadata, nestedProtobufMessage, validation);
        if (shouldValidateMessageName) {
            nestedValidator.validateMessageName(nestedMessageLocation(nestedMetadata, fieldValidation));
        }
        nestedValidator.validate();
    }

    private void reportMissingMetadata(Descriptor nestedProtobufMessage, MessageFieldValidation fieldValidation) {
        fieldValidation.addMismatch(
                "mapped to protobuf descriptor "
                        + nestedProtobufMessage.getFullName() + " has no discovered metadata for nested Java type "
                        + fieldValidation.javaField().getEffectiveResolvedType().getTypeName()
        );
    }

    private static String nestedMessageLocation(MessageMetadata nestedMetadata, MessageFieldValidation fieldValidation) {
        return fieldValidation.location() + " targets Java message " + nestedMetadata.getRawType().getName();
    }

    private static boolean canValidateNestedMessage(FieldMetadata javaField, FieldDescriptor protobufField) {
        return javaField.getProtoBufType() == ProtoBufType.Message
                && protobufField.getType() == FieldDescriptor.Type.MESSAGE
                && !RepeatedElementPolicy.isUnsupportedNestedElement(javaField)
                && (!javaField.isMap() || protobufField.isMapField());
    }

    private void reportUnmappedProtobufFields(Map<Integer, List<FieldMetadata>> javaFieldsByNumber) {
        for (FieldDescriptor protobufField : protobufMessage.getFields()) {
            if (!javaFieldsByNumber.containsKey(protobufField.getNumber())) {
                reportUnmappedProtobufField(protobufField);
            }
        }
    }

    private void reportUnmappedProtobufField(FieldDescriptor protobufField) {
        validation.addMismatch(
                "Java type " + javaMessage.getRawType().getName() + " has no field mapped to protobuf descriptor "
                        + protobufField.getFullName() + " (#" + protobufField.getNumber() + ")"
        );
    }
}
