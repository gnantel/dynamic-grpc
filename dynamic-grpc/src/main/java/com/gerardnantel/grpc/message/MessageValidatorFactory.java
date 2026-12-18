package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.writer.FieldWriterFactory;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.google.protobuf.Descriptors.Descriptor;
import com.google.protobuf.Descriptors.FieldDescriptor;
import java.util.List;

/**
 * Creates per-message schema validators and provides their shared collaborators.
 */
final class MessageValidatorFactory {
    private final MessageMetadataRegistry metadataRegistry;
    private final AnySchemaValidator anyValidator;
    private final MessageFieldSchemaValidator fieldValidator;

    MessageValidatorFactory(
            MessageMetadataRegistry metadataRegistry,
            ProtoSchema schema,
            FieldWriterFactory fieldWriterFactory
    ) {
        this.metadataRegistry = metadataRegistry;
        anyValidator = new AnySchemaValidator(schema);
        fieldValidator = new MessageFieldSchemaValidator(fieldWriterFactory);
    }

    MessageValidator create(
            MessageMetadata javaMessage,
            Descriptor protobufMessage,
            MessageValidation validation
    ) {
        return new MessageValidator(this, javaMessage, protobufMessage, validation);
    }

    void validateFieldsSharingNumber(
            MessageMetadata javaMessage,
            List<FieldMetadata> javaFields,
            MessageValidation validation
    ) {
        MessageFieldNumberValidator.validate(javaMessage, javaFields, validation.mismatches());
    }

    void validateField(
            MessageMetadata javaMessage,
            FieldMetadata javaField,
            FieldDescriptor protobufField,
            MessageValidation validation
    ) {
        fieldValidator.validate(javaMessage, javaField, protobufField, validation.mismatches());
    }

    Descriptor validateAny(
            MessageMetadata javaMessage,
            FieldMetadata javaField,
            FieldDescriptor protobufField,
            MessageValidation validation
    ) {
        return anyValidator.validate(javaMessage, javaField, protobufField, validation.mismatches());
    }

    MessageMetadata findMetadata(FieldMetadata javaField) {
        return metadataRegistry.getForType(javaField.getEffectiveResolvedType());
    }
}
