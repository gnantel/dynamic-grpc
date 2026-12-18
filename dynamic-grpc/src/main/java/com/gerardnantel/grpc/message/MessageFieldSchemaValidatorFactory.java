package com.gerardnantel.grpc.message;

import com.google.protobuf.Descriptors.FieldDescriptor;

/**
 * Creates per-field validators for ordinary protobuf field mappings.
 */
final class MessageFieldSchemaValidatorFactory {
    private static final ProtobufDefaultSchemaValidator defaultFieldValueValidator = new ProtobufDefaultSchemaValidator();

    MessageFieldSchemaValidator create(
            FieldDescriptor protobufField,
            MessageFieldValidation fieldValidation
    ) {
        return new MessageFieldSchemaValidator(defaultFieldValueValidator, protobufField, fieldValidation);
    }
}
