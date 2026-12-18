package com.gerardnantel.grpc.message;

import static com.gerardnantel.grpc.message.MessageValidationDiagnostics.formatJavaFieldLocation;
import static com.gerardnantel.grpc.message.MessageSchemaValidator.protobufNameFromTypeUrl;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.ProtoBufType;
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
        validateMessageName("Java type " + javaMessage.getRawType().getName(), javaMessage, protobufMessage, validation);
        validate();
    }

    private static void validateMessageName(
            String javaMessageLocation,
            MessageMetadata javaMessage,
            Descriptor protobufMessage,
            MessageValidation validation
    ) {
        String expectedName = protobufNameFromTypeUrl(javaMessage.getTypeUrl());
        if (expectedName.equals(protobufMessage.getFullName())) {
            return;
        }
        validation.report(
                javaMessageLocation + " has protobuf name " + expectedName + " but protobuf descriptor is "
                        + protobufMessage.getFullName()
        );
    }

    private void validate() {
        if (!validation.markMessagePairValidated(javaMessage, protobufMessage)) {
            return;
        }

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
        MessageFieldNumberValidator.validate(javaMessage, javaFieldsWithNumber, validation.mismatches());
        for (FieldMetadata javaField : javaFieldsWithNumber) {
            validateJavaField(javaField);
        }
    }

    private void validateJavaField(FieldMetadata javaField) {
        FieldDescriptor protobufField = protobufMessage.findFieldByNumber(javaField.getFieldNumber());
        if (protobufField == null) {
            reportMissingProtobufField(javaField);
            return;
        }
        dependencies.fieldValidator().validate(javaMessage, javaField, protobufField, validation.mismatches());
        validateNestedMessage(javaField, protobufField);
    }

    private void reportMissingProtobufField(FieldMetadata javaField) {
        validation.report(
                formatJavaFieldLocation(javaMessage, javaField) + " has no field #" + javaField.getFieldNumber()
                        + " in protobuf descriptor " + protobufMessage.getFullName()
        );
    }

    private void validateNestedMessage(FieldMetadata javaField, FieldDescriptor protobufField) {
        if (javaField.isAny()) {
            validateAny(javaField, protobufField);
            return;
        }
        if (canValidateNestedMessage(javaField, protobufField)) {
            validateRegisteredMessage(javaField, protobufField.getMessageType(), !protobufField.isMapField());
        }
    }

    private void validateAny(FieldMetadata javaField, FieldDescriptor protobufField) {
        Descriptor payloadDescriptor = dependencies
                .anyValidator()
                .validate(javaMessage, javaField, protobufField, validation.mismatches());
        if (payloadDescriptor == null) {
            return;
        }
        validateRegisteredMessage(javaField, payloadDescriptor, true);
    }

    private void validateRegisteredMessage(
            FieldMetadata javaField,
            Descriptor nestedProtobufMessage,
            boolean shouldValidateMessageName
    ) {
        MessageMetadata nestedMetadata = dependencies
                .metadataRegistry()
                .getForType(javaField.getEffectiveResolvedType());
        if (nestedMetadata == null) {
            reportMissingMetadata(javaField, nestedProtobufMessage);
            return;
        }
        if (shouldValidateMessageName) {
            validateNestedMessageName(javaField, nestedMetadata, nestedProtobufMessage);
        }
        validatorFactory.create(nestedMetadata, nestedProtobufMessage, validation).validate();
    }

    private void reportMissingMetadata(FieldMetadata javaField, Descriptor nestedProtobufMessage) {
        validation.report(
                formatJavaFieldLocation(javaMessage, javaField) + " mapped to protobuf descriptor "
                        + nestedProtobufMessage.getFullName() + " has no discovered metadata for nested Java type "
                        + javaField.getEffectiveResolvedType().getTypeName()
        );
    }

    private void validateNestedMessageName(
            FieldMetadata javaField,
            MessageMetadata nestedMetadata,
            Descriptor nestedProtobufMessage
    ) {
        validateMessageName(
                formatJavaFieldLocation(javaMessage, javaField) + " targets Java message " + nestedMetadata.getRawType().getName(),
                nestedMetadata,
                nestedProtobufMessage,
                validation
        );
    }

    private static boolean canValidateNestedMessage(FieldMetadata javaField, FieldDescriptor protobufField) {
        return javaField.getProtoBufType() == ProtoBufType.Message
                && protobufField.getType() == FieldDescriptor.Type.MESSAGE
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
        validation.report(
                "Java type " + javaMessage.getRawType().getName() + " has no field mapped to protobuf descriptor "
                        + protobufField.getFullName() + " (#" + protobufField.getNumber() + ")"
        );
    }
}
