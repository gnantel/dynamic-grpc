package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.field.FieldMetadataFactory;
import com.gerardnantel.grpc.message.MessageMetadataDiscoverer;
import com.gerardnantel.grpc.message.MessageMetadataRegistry;
import com.gerardnantel.grpc.message.MessageParserRegistryPopulator;
import com.gerardnantel.grpc.message.MessageWriterRegistryPopulator;
import com.gerardnantel.grpc.utils.ReflectionUtils;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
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

    public RpcServiceFactory(
            MessageMetadataRegistry messageMetadataRegistry,
            FieldMetadataFactory fieldMetadataFactory,
            MessageParserRegistryPopulator messageParserRegistryPopulator,
            MessageWriterRegistryPopulator messageWriterRegistryPopulator,
            ServerServiceDefinitionFactory serverServiceDefinitionFactory
    ) {
        this.messageMetadataRegistry = messageMetadataRegistry;
        this.fieldMetadataFactory = fieldMetadataFactory;
        this.messageParserRegistryPopulator = messageParserRegistryPopulator;
        this.messageWriterRegistryPopulator = messageWriterRegistryPopulator;
        this.serverServiceDefinitionFactory = serverServiceDefinitionFactory;
    }

    public RpcService create(Object service) {
        ServiceMetadata serviceMetadata = new ServiceMetadata(service.getClass());
        discoverMethods(serviceMetadata);
        Iterable<Type> newMessageTypes = discoverNewMessages(serviceMetadata);
        messageParserRegistryPopulator.addMessageTypes(newMessageTypes);
        messageWriterRegistryPopulator.addMessageTypes(newMessageTypes);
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

    private Iterable<Type> discoverNewMessages(ServiceMetadata serviceMetadata) {
        MessageMetadataDiscoverer messageMetadataDiscoverer = new MessageMetadataDiscoverer(
                messageMetadataRegistry,
                fieldMetadataFactory,
                serviceMetadata
        );
        return messageMetadataDiscoverer.discoverMessages();
    }
}
