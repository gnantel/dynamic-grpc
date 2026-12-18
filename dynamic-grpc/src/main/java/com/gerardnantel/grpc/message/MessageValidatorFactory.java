package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.google.protobuf.Descriptors.Descriptor;

/**
 * Creates per-message schema validators.
 */
final class MessageValidatorFactory {
    private final MessageValidatorDependencies dependencies;

    MessageValidatorFactory(MessageMetadataRegistry metadataRegistry, ProtoSchema schema) {
        dependencies = new MessageValidatorDependencies(
                metadataRegistry,
                new AnySchemaValidatorFactory(schema),
                new MessageFieldSchemaValidatorFactory()
        );
    }

    MessageValidator create(
            MessageMetadata javaMessage,
            Descriptor protobufMessage,
            MessageValidation validation
    ) {
        return new MessageValidator(this, dependencies, javaMessage, protobufMessage, validation);
    }
}
