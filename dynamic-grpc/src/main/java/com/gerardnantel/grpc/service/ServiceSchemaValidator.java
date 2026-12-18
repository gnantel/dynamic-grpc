package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.message.MessageMetadataRegistry;
import com.gerardnantel.grpc.message.MessageSchemaValidator;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.gerardnantel.grpc.schema.SchemaValidation;
import com.google.protobuf.Descriptors.ServiceDescriptor;
import java.util.Objects;

/**
 * Validates discovered Java services and their messages against protobuf service descriptors.
 */
public final class ServiceSchemaValidator {
    private final ProtoSchema schema;

    private ServiceSchemaValidator(ProtoSchema schema) {
        this.schema = schema;
    }

    public static ServiceSchemaValidator createForOptionalSchema(ProtoSchema schema) {
        return schema == null ? null : new ServiceSchemaValidator(schema);
    }

    void validateServiceMappings(ServiceMetadata javaService, MessageMetadataRegistry messageMetadataRegistry) {
        Objects.requireNonNull(javaService, "javaService");
        ServiceDescriptor protobufService = findProtobufService(javaService);
        new ServiceValidator(
                javaService,
                protobufService,
                messageMetadataRegistry,
                new MessageSchemaValidator(messageMetadataRegistry, schema)
        ).validate();
    }

    private ServiceDescriptor findProtobufService(ServiceMetadata javaService) {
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
}
