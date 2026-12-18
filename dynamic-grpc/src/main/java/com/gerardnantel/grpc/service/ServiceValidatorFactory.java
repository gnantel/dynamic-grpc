package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.message.MessageMetadataRegistry;
import com.gerardnantel.grpc.message.MessageSchemaValidator;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.google.protobuf.Descriptors.ServiceDescriptor;

/**
 * Creates per-service schema validators and their shared RPC validation collaborators.
 */
final class ServiceValidatorFactory {
    private final ProtoSchema schema;

    ServiceValidatorFactory(ProtoSchema schema) {
        this.schema = schema;
    }

    ServiceValidator create(
            ServiceMetadata javaService,
            ServiceDescriptor protobufService,
            MessageMetadataRegistry messageMetadataRegistry
    ) {
        MessageSchemaValidator messageSchemaValidator = new MessageSchemaValidator(messageMetadataRegistry, schema);
        RpcMethodSchemaValidatorFactory methodValidatorFactory = new RpcMethodSchemaValidatorFactory(
                messageMetadataRegistry,
                messageSchemaValidator
        );
        return new ServiceValidator(javaService, protobufService, methodValidatorFactory);
    }
}
