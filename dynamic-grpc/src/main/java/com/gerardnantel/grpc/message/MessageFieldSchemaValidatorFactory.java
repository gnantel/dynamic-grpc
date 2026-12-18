package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.writer.FieldWriterFactory;
import com.google.protobuf.Descriptors.FieldDescriptor;

/**
 * Creates per-field validators for ordinary protobuf field mappings.
 */
final class MessageFieldSchemaValidatorFactory {
    private final ProtobufDefaultSchemaValidator defaultValidator;

    MessageFieldSchemaValidatorFactory(FieldWriterFactory fieldWriterFactory) {
        defaultValidator = new ProtobufDefaultSchemaValidator(fieldWriterFactory);
    }

    MessageFieldSchemaValidator create(
            MessageMetadata javaMessage,
            FieldMetadata javaField,
            FieldDescriptor protobufField,
            MessageValidation validation
    ) {
        return new MessageFieldSchemaValidator(defaultValidator, javaMessage, javaField, protobufField, validation);
    }
}
