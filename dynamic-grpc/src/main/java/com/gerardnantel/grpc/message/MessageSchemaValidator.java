package com.gerardnantel.grpc.message;

import static com.gerardnantel.grpc.message.MessageValidationDiagnostics.formatJavaFieldLocation;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.ProtoBufType;
import com.gerardnantel.grpc.field.writer.FieldWriterFactory;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.google.protobuf.Descriptors.Descriptor;
import com.google.protobuf.Descriptors.FieldDescriptor;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Validates discovered Java message metadata against protobuf message descriptors.
 *
 * <p>
 * Validation follows nested messages, map entries, and {@code Any} payload types while avoiding repeated work for recursive message graphs.
 * All discovered mismatches are reported together.
 */
public final class MessageSchemaValidator {
    private static final String TYPE_URL_SEPARATOR = "/";

    private final MessageMetadataRegistry metadataRegistry;
    private final AnySchemaValidator anyValidator;
    private final MessageFieldSchemaValidator fieldValidator;
    private final MessageFieldNumberValidator fieldNumberValidator = new MessageFieldNumberValidator();

    public MessageSchemaValidator(
            MessageMetadataRegistry metadataRegistry,
            ProtoSchema schema,
            FieldWriterFactory fieldWriterFactory
    ) {
        this.metadataRegistry = metadataRegistry;
        anyValidator = new AnySchemaValidator(schema);
        fieldValidator = new MessageFieldSchemaValidator(fieldWriterFactory);
    }

    public void validate(MessageMetadata javaMessage, Descriptor protobufMessage) {
        List<String> mismatches = new ArrayList<>();
        validateRootMessageName(javaMessage, protobufMessage, mismatches);
        validateMessage(javaMessage, protobufMessage, new HashSet<>(), mismatches);
        if (!mismatches.isEmpty()) {
            throw new IllegalArgumentException("Message schema validation failed:\n - " + String.join("\n - ", mismatches));
        }
    }

    private void validateRootMessageName(
            MessageMetadata javaMessage,
            Descriptor protobufMessage,
            List<String> mismatches
    ) {
        validateMessageName(
                "Java type " + javaMessage.getRawType().getName(),
                javaMessage,
                protobufMessage,
                mismatches
        );
    }

    private void validateMessageName(
            String javaMessageLocation,
            MessageMetadata javaMessage,
            Descriptor protobufMessage,
            List<String> mismatches
    ) {
        String expectedName = protobufNameFromTypeUrl(javaMessage.getTypeUrl());
        if (expectedName.equals(protobufMessage.getFullName())) {
            return;
        }
        mismatches.add(
                javaMessageLocation + " has protobuf name " + expectedName + " but protobuf descriptor is "
                        + protobufMessage.getFullName()
        );
    }

    private void validateMessage(
            MessageMetadata javaMessage,
            Descriptor protobufMessage,
            Set<MessageDescriptorPair> validatedMessagePairs,
            List<String> mismatches
    ) {
        if (!validatedMessagePairs.add(new MessageDescriptorPair(javaMessage.getType(), protobufMessage))) {
            return;
        }

        Map<Integer, List<FieldMetadata>> javaFieldsByNumber = indexJavaFieldsByNumber(javaMessage);
        validateJavaFields(javaMessage, protobufMessage, javaFieldsByNumber, validatedMessagePairs, mismatches);
        reportUnmappedProtobufFields(javaMessage, javaFieldsByNumber, protobufMessage, mismatches);
    }

    private Map<Integer, List<FieldMetadata>> indexJavaFieldsByNumber(MessageMetadata javaMessage) {
        Map<Integer, List<FieldMetadata>> fieldsByNumber = new LinkedHashMap<>();
        for (FieldMetadata field : javaMessage.getFields()) {
            fieldsByNumber.computeIfAbsent(field.getFieldNumber(), unused -> new ArrayList<>()).add(field);
        }
        return fieldsByNumber;
    }

    private void validateJavaFields(
            MessageMetadata javaMessage,
            Descriptor protobufMessage,
            Map<Integer, List<FieldMetadata>> javaFieldsByNumber,
            Set<MessageDescriptorPair> validatedMessagePairs,
            List<String> mismatches
    ) {
        for (List<FieldMetadata> javaFieldsWithNumber : javaFieldsByNumber.values()) {
            validateJavaFieldsSharingNumber(
                    javaMessage,
                    protobufMessage,
                    javaFieldsWithNumber,
                    validatedMessagePairs,
                    mismatches
            );
        }
    }

    private void validateJavaFieldsSharingNumber(
            MessageMetadata javaMessage,
            Descriptor protobufMessage,
            List<FieldMetadata> javaFieldsWithNumber,
            Set<MessageDescriptorPair> validatedMessagePairs,
            List<String> mismatches
    ) {
        fieldNumberValidator.validate(javaMessage, javaFieldsWithNumber, mismatches);
        for (FieldMetadata javaField : javaFieldsWithNumber) {
            validateJavaField(javaMessage, protobufMessage, javaField, validatedMessagePairs, mismatches);
        }
    }

    private void validateJavaField(
            MessageMetadata javaMessage,
            Descriptor protobufMessage,
            FieldMetadata javaField,
            Set<MessageDescriptorPair> validatedMessagePairs,
            List<String> mismatches
    ) {
        FieldDescriptor protobufField = protobufMessage.findFieldByNumber(javaField.getFieldNumber());
        if (protobufField == null) {
            mismatches.add(
                    formatJavaFieldLocation(javaMessage, javaField) + " has no field #" + javaField.getFieldNumber()
                            + " in protobuf descriptor " + protobufMessage.getFullName()
            );
            return;
        }
        validateField(javaMessage, javaField, protobufField, validatedMessagePairs, mismatches);
    }

    private void validateField(
            MessageMetadata javaMessage,
            FieldMetadata javaField,
            FieldDescriptor protobufField,
            Set<MessageDescriptorPair> validatedMessagePairs,
            List<String> mismatches
    ) {
        fieldValidator.validate(javaMessage, javaField, protobufField, mismatches);
        validateNestedMessage(javaMessage, javaField, protobufField, validatedMessagePairs, mismatches);
    }

    private void validateNestedMessage(
            MessageMetadata javaMessage,
            FieldMetadata javaField,
            FieldDescriptor protobufField,
            Set<MessageDescriptorPair> validatedMessagePairs,
            List<String> mismatches
    ) {
        if (javaField.isAny()) {
            validateAny(javaMessage, javaField, protobufField, validatedMessagePairs, mismatches);
            return;
        }
        if (javaField.getProtoBufType() != ProtoBufType.Message || protobufField.getType() != FieldDescriptor.Type.MESSAGE) {
            return;
        }
        if (javaField.isMap() && !protobufField.isMapField()) {
            return;
        }
        validateRegisteredMessage(
                javaMessage,
                javaField,
                protobufField.getMessageType(),
                !protobufField.isMapField(),
                validatedMessagePairs,
                mismatches
        );
    }

    private void validateAny(
            MessageMetadata javaMessage,
            FieldMetadata javaField,
            FieldDescriptor protobufField,
            Set<MessageDescriptorPair> validatedMessagePairs,
            List<String> mismatches
    ) {
        Descriptor payloadDescriptor = anyValidator.validate(javaMessage, javaField, protobufField, mismatches);
        if (payloadDescriptor == null) {
            return;
        }
        validateRegisteredMessage(javaMessage, javaField, payloadDescriptor, true, validatedMessagePairs, mismatches);
    }

    private void validateRegisteredMessage(
            MessageMetadata javaMessage,
            FieldMetadata javaField,
            Descriptor protobufMessage,
            boolean shouldValidateMessageName,
            Set<MessageDescriptorPair> validatedMessagePairs,
            List<String> mismatches
    ) {
        MessageMetadata nestedMetadata = metadataRegistry.getForType(javaField.getEffectiveResolvedType());
        if (nestedMetadata == null) {
            mismatches.add(
                    formatJavaFieldLocation(javaMessage, javaField) + " mapped to protobuf descriptor " + protobufMessage.getFullName()
                            + " has no discovered metadata for nested Java type " + javaField.getEffectiveResolvedType().getTypeName()
            );
            return;
        }
        if (shouldValidateMessageName) {
            validateMessageName(
                    formatJavaFieldLocation(javaMessage, javaField) + " targets Java message " + nestedMetadata.getRawType().getName(),
                    nestedMetadata,
                    protobufMessage,
                    mismatches
            );
        }
        validateMessage(nestedMetadata, protobufMessage, validatedMessagePairs, mismatches);
    }

    private void reportUnmappedProtobufFields(
            MessageMetadata javaMessage,
            Map<Integer, List<FieldMetadata>> javaFieldsByNumber,
            Descriptor protobufMessage,
            List<String> mismatches
    ) {
        for (FieldDescriptor protobufField : protobufMessage.getFields()) {
            if (!javaFieldsByNumber.containsKey(protobufField.getNumber())) {
                mismatches.add(
                        "Java type " + javaMessage.getRawType().getName() + " has no field mapped to protobuf descriptor "
                                + protobufField.getFullName() + " (#" + protobufField.getNumber() + ")"
                );
            }
        }
    }

    static String protobufNameFromTypeUrl(String typeUrl) {
        int separatorIndex = typeUrl.lastIndexOf(TYPE_URL_SEPARATOR);
        return separatorIndex < 0 ? typeUrl : typeUrl.substring(separatorIndex + 1);
    }

    private record MessageDescriptorPair(Type javaType, Descriptor protobufMessage) {
    }
}
