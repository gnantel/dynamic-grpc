package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.google.protobuf.Descriptors.FieldDescriptor;

/**
 * Creates per-field validators for protobuf {@code Any} mappings.
 */
final class AnySchemaValidatorFactory {
    private final ProtoSchema schema;

    AnySchemaValidatorFactory(ProtoSchema schema) {
        this.schema = schema;
    }

    AnySchemaValidator create(
            MessageMetadata javaMessage,
            FieldMetadata javaField,
            FieldDescriptor protobufField,
            MessageValidation validation
    ) {
        return new AnySchemaValidator(schema, javaMessage, javaField, protobufField, validation);
    }
}
