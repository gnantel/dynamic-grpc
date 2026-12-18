package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.message.MessageMetadataRegistry;
import com.gerardnantel.grpc.message.MessageSchemaValidator;
import com.google.protobuf.Descriptors.MethodDescriptor;

/**
 * Creates per-RPC schema validators with shared message validation collaborators.
 */
final class RpcMethodSchemaValidatorFactory {
    private final MessageMetadataRegistry messageMetadataRegistry;
    private final MessageSchemaValidator messageSchemaValidator;

    RpcMethodSchemaValidatorFactory(
            MessageMetadataRegistry messageMetadataRegistry,
            MessageSchemaValidator messageSchemaValidator
    ) {
        this.messageMetadataRegistry = messageMetadataRegistry;
        this.messageSchemaValidator = messageSchemaValidator;
    }

    RpcMethodSchemaValidator create(
            MethodMetadata javaMethod,
            MethodDescriptor protobufMethod,
            ServiceValidation validation
    ) {
        return new RpcMethodSchemaValidator(
                javaMethod,
                protobufMethod,
                messageMetadataRegistry,
                messageSchemaValidator,
                validation
        );
    }
}
