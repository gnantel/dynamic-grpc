package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.field.FieldMetadataFactory;
import com.gerardnantel.grpc.message.MessageDiscoverySession;
import com.gerardnantel.grpc.message.MessageFieldDiscovery;
import com.gerardnantel.grpc.message.MessageMetadataRegistry;
import com.gerardnantel.grpc.message.MessageParserRegistryPopulator;
import com.gerardnantel.grpc.message.MessageWriterRegistryPopulator;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.gerardnantel.grpc.utils.ReflectionUtils;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Optional;

/**
 * Discovers service metadata and creates dynamically bound gRPC services.
 */
public class RpcServiceFactory {
    private final MessageMetadataRegistry messageMetadataRegistry;
    private final MessageFieldDiscovery fieldDiscovery;
    private final MessageParserRegistryPopulator messageParserRegistryPopulator;
    private final MessageWriterRegistryPopulator messageWriterRegistryPopulator;
    private final ServerServiceDefinitionFactory serverServiceDefinitionFactory;
    private final Optional<ProtoSchema> schema;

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
            ProtoSchema schema
    ) {
        this.messageMetadataRegistry = messageMetadataRegistry;
        this.schema = Optional.ofNullable(schema);
        fieldDiscovery = new MessageFieldDiscovery(fieldMetadataFactory, this.schema);
        this.messageParserRegistryPopulator = messageParserRegistryPopulator;
        this.messageWriterRegistryPopulator = messageWriterRegistryPopulator;
        this.serverServiceDefinitionFactory = serverServiceDefinitionFactory;
    }

    public RpcService create(Object service) {
        ServiceMetadata serviceMetadata = new ServiceMetadata(service.getClass());
        discoverMethods(serviceMetadata);
        discoverAndValidateMessages(serviceMetadata);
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

    private void discoverAndValidateMessages(ServiceMetadata serviceMetadata) {
        Optional<ServiceSchemaValidator> validator = schema.map(descriptors -> new ServiceSchemaValidator(descriptors, serviceMetadata));
        MessageDiscoverySession discoverySession = new MessageDiscoverySession(
                messageMetadataRegistry,
                fieldDiscovery,
                messageParserRegistryPopulator,
                messageWriterRegistryPopulator,
                serviceMetadata
        );
        validator.ifPresentOrElse(
                schemaValidator -> schemaValidator.validateServiceMappings(discoverySession.discoveredMetadataRegistry()),
                discoverySession::validateRepeatedFields
        );
        discoverySession.commit();
    }
}
