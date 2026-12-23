package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.field.FieldMetadataFactory;
import com.gerardnantel.grpc.message.MessageDiscoverySession;
import com.gerardnantel.grpc.message.MessageFieldDiscovery;
import com.gerardnantel.grpc.message.MessageMarshallerFactory;
import com.gerardnantel.grpc.message.MessageMetadataRegistry;
import com.gerardnantel.grpc.message.MessageParserRegistryPopulator;
import com.gerardnantel.grpc.message.MessageWriterRegistryPopulator;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.gerardnantel.grpc.utils.ReflectionUtils;
import io.grpc.MethodDescriptor;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Prepares the wire contract from an annotated type without requiring a service implementation. Descriptors use the parsers and writers
 * registered after successful message validation.
 */
public final class RpcContractFactory {
    private final MessageMetadataRegistry messageMetadataRegistry;
    private final MessageParserRegistryPopulator messageParserRegistryPopulator;
    private final MessageWriterRegistryPopulator messageWriterRegistryPopulator;
    private final MessageMarshallerFactory messageMarshallerFactory;
    private final MessageFieldDiscovery fieldDiscovery;
    private final Optional<ProtoSchema> schema;

    public RpcContractFactory(
            MessageMetadataRegistry messageMetadataRegistry,
            MessageParserRegistryPopulator messageParserRegistryPopulator,
            MessageWriterRegistryPopulator messageWriterRegistryPopulator,
            MessageMarshallerFactory messageMarshallerFactory,
            FieldMetadataFactory fieldMetadataFactory,
            ProtoSchema schema
    ) {
        this.messageMetadataRegistry = messageMetadataRegistry;
        this.messageParserRegistryPopulator = messageParserRegistryPopulator;
        this.messageWriterRegistryPopulator = messageWriterRegistryPopulator;
        this.messageMarshallerFactory = messageMarshallerFactory;
        Optional<ProtoSchema> optionalSchema = Optional.ofNullable(schema);
        fieldDiscovery = new MessageFieldDiscovery(fieldMetadataFactory, optionalSchema);
        this.schema = optionalSchema;
    }

    RpcContract create(Class<?> serviceType) {
        return create(new ServiceMetadata(serviceType));
    }

    RpcContract create(ServiceMetadata serviceMetadata) {
        discoverMethods(serviceMetadata);
        discoverAndValidateMessages(serviceMetadata);
        return new RpcContract(serviceMetadata.getName(), createMethodDescriptors(serviceMetadata));
    }

    private static void discoverMethods(ServiceMetadata serviceMetadata) {
        if (serviceMetadata.getType().isInterface()) {
            InterfaceMethodDiscovery.discover(serviceMetadata);
        } else {
            discoverClassMethods(serviceMetadata);
        }
    }

    private static void discoverClassMethods(ServiceMetadata serviceMetadata) {
        Map<Method, GrpcMethod> annotationsByMethod = ReflectionUtils.getDeclaredMethodsWithAnnotation(
                serviceMetadata.getType(),
                GrpcMethod.class
        );

        for (Map.Entry<Method, GrpcMethod> entry : annotationsByMethod.entrySet()) {
            serviceMetadata.addMethod(new MethodMetadata(entry.getKey(), serviceMetadata, entry.getValue()));
        }
    }

    private void discoverAndValidateMessages(ServiceMetadata serviceMetadata) {
        Optional<ServiceSchemaValidator> validator = schema.map(descriptors -> new ServiceSchemaValidator(serviceMetadata, descriptors));
        MessageDiscoverySession discoverySession = new MessageDiscoverySession(
                messageMetadataRegistry,
                messageParserRegistryPopulator,
                messageWriterRegistryPopulator,
                fieldDiscovery,
                serviceMetadata
        );
        validator.ifPresentOrElse(
                schemaValidator -> schemaValidator.validateServiceMappings(discoverySession.discoveredMetadataRegistry()),
                discoverySession::validateRepeatedFields
        );
        if (serviceMetadata.isClient()) {
            discoverySession.validateClientMessages(serviceMetadata);
        }
        discoverySession.commit();
    }

    private Map<MethodMetadata, MethodDescriptor<?, ?>> createMethodDescriptors(ServiceMetadata service) {
        Map<MethodMetadata, MethodDescriptor<?, ?>> descriptors = new HashMap<>();
        for (MethodMetadata method : service.getMethods()) {
            descriptors.put(method, createMethodDescriptor(method));
        }
        return Map.copyOf(descriptors);
    }

    private MethodDescriptor<?, ?> createMethodDescriptor(MethodMetadata method) {
        return MethodDescriptor.newBuilder()
                .setType(method.getGrpcCallType())
                .setFullMethodName(method.getName())
                .setSampledToLocalTracing(true)
                .setRequestMarshaller(messageMarshallerFactory.create(method.getRequestType()))
                .setResponseMarshaller(messageMarshallerFactory.create(method.getResponseType()))
                .build();
    }
}
