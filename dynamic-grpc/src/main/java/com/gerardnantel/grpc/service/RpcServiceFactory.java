package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.field.FieldMetadataFactory;
import com.gerardnantel.grpc.message.MessageDiscoverySession;
import com.gerardnantel.grpc.message.MessageMetadataRegistry;
import com.gerardnantel.grpc.message.MessageParserRegistryPopulator;
import com.gerardnantel.grpc.message.MessageWriterRegistryPopulator;
import com.gerardnantel.grpc.utils.ReflectionUtils;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * Discovers service metadata and creates dynamically bound gRPC services.
 */
public class RpcServiceFactory {
    private final MessageMetadataRegistry messageMetadataRegistry;
    private final FieldMetadataFactory fieldMetadataFactory;
    private final MessageParserRegistryPopulator messageParserRegistryPopulator;
    private final MessageWriterRegistryPopulator messageWriterRegistryPopulator;
    private final ServerServiceDefinitionFactory serverServiceDefinitionFactory;
    private final ServiceSchemaValidator serviceSchemaValidator;

    public RpcServiceFactory(
            MessageMetadataRegistry messageMetadataRegistry,
            FieldMetadataFactory fieldMetadataFactory,
            MessageParserRegistryPopulator messageParserRegistryPopulator,
            MessageWriterRegistryPopulator messageWriterRegistryPopulator,
            ServerServiceDefinitionFactory serverServiceDefinitionFactory
    ) {
        this(
                messageMetadataRegistry,
                fieldMetadataFactory,
                messageParserRegistryPopulator,
                messageWriterRegistryPopulator,
                serverServiceDefinitionFactory,
                null
        );
    }

    public RpcServiceFactory(
            MessageMetadataRegistry messageMetadataRegistry,
            FieldMetadataFactory fieldMetadataFactory,
            MessageParserRegistryPopulator messageParserRegistryPopulator,
            MessageWriterRegistryPopulator messageWriterRegistryPopulator,
            ServerServiceDefinitionFactory serverServiceDefinitionFactory,
            ServiceSchemaValidator serviceSchemaValidator
    ) {
        this.messageMetadataRegistry = messageMetadataRegistry;
        this.fieldMetadataFactory = fieldMetadataFactory;
        this.messageParserRegistryPopulator = messageParserRegistryPopulator;
        this.messageWriterRegistryPopulator = messageWriterRegistryPopulator;
        this.serverServiceDefinitionFactory = serverServiceDefinitionFactory;
        this.serviceSchemaValidator = serviceSchemaValidator;
    }

    public RpcService create(Object service) {
        ServiceMetadata serviceMetadata = new ServiceMetadata(service.getClass());
        discoverMethods(serviceMetadata);
        MessageDiscoverySession discoverySession = discoverMessages(serviceMetadata);
        validateServiceAgainstSchema(serviceMetadata, discoverySession.discoveredMetadataRegistry());
        validateParserStorageWithoutSchema(discoverySession);
        discoverySession.commit();
        return new RpcService(serverServiceDefinitionFactory.create(service, serviceMetadata));
    }

    private void discoverMethods(ServiceMetadata serviceMetadata) {
        Map<Method, GrpcMethod> annotationsByMethod = ReflectionUtils.getDeclaredMethodsWithAnnotation(
                serviceMetadata.getType(),
                GrpcMethod.class
        );

        for (Map.Entry<Method, GrpcMethod> entry : annotationsByMethod.entrySet()) {
            serviceMetadata.addMethod(new MethodMetadata(serviceMetadata, entry.getKey(), entry.getValue()));
        }
    }

    private MessageDiscoverySession discoverMessages(ServiceMetadata serviceMetadata) {
        return new MessageDiscoverySession(
                messageMetadataRegistry,
                fieldMetadataFactory,
                messageParserRegistryPopulator,
                messageWriterRegistryPopulator,
                serviceMetadata
        );
    }

    private void validateServiceAgainstSchema(
            ServiceMetadata serviceMetadata,
            MessageMetadataRegistry discoveredMetadataRegistry
    ) {
        if (hasServiceSchemaValidator()) {
            serviceSchemaValidator.validateServiceMappings(serviceMetadata, discoveredMetadataRegistry);
        }
    }

    private boolean hasServiceSchemaValidator() {
        return serviceSchemaValidator != null;
    }

    private void validateParserStorageWithoutSchema(MessageDiscoverySession discoverySession) {
        if (!hasServiceSchemaValidator()) {
            discoverySession.validateParserStorage();
        }
    }
}
