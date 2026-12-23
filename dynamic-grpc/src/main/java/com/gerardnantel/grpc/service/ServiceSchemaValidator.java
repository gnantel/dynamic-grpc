package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.message.MessageMetadataRegistry;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.gerardnantel.grpc.schema.SchemaValidation;
import com.google.protobuf.Descriptors.ServiceDescriptor;

/**
 * Resolves the service before message discovery so a missing service is reported before its fields are inferred. Full RPC validation needs
 * the completed message graph.
 */
final class ServiceSchemaValidator {
    private final ServiceMetadata javaService;
    private final ServiceDescriptor protobufService;
    private final ServiceValidatorFactory validatorFactory;

    ServiceSchemaValidator(ServiceMetadata javaService, ProtoSchema schema) {
        this.javaService = javaService;
        protobufService = findProtobufService(schema, javaService);
        validatorFactory = new ServiceValidatorFactory(schema);
    }

    private static ServiceDescriptor findProtobufService(ProtoSchema schema, ServiceMetadata javaService) {
        try {
            return schema.getServiceDescriptor(javaService.getName());
        } catch (IllegalArgumentException exception) {
            SchemaValidation validation = new SchemaValidation("Service schema validation failed");
            validation.addMismatch(
                    "Java service " + javaService.getType().getName() + " declares protobuf service " + javaService.getName()
                            + " but the schema contains no such service descriptor"
            );
            validation.throwIfInvalid();
            throw exception;
        }
    }

    void validateServiceMappings(MessageMetadataRegistry messageMetadataRegistry) {
        validatorFactory.create(javaService, protobufService, messageMetadataRegistry).validate();
    }
}
