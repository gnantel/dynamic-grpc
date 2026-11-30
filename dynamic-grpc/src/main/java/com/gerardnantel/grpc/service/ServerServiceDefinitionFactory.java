package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.MethodType;
import com.gerardnantel.grpc.message.MessageMarshaller;
import com.gerardnantel.grpc.message.MessageMarshallerFactory;
import io.grpc.MethodDescriptor;
import io.grpc.ServerCallHandler;
import io.grpc.ServerServiceDefinition;
import io.grpc.ServiceDescriptor;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

/**
 * Creates gRPC server definitions from discovered service metadata.
 */
public class ServerServiceDefinitionFactory {
    private final MessageMarshallerFactory messageMarshallerFactory;

    public ServerServiceDefinitionFactory(MessageMarshallerFactory messageMarshallerFactory) {
        this.messageMarshallerFactory = messageMarshallerFactory;
    }

    public <RequestType, ResponseType> ServerServiceDefinition create(Object service, ServiceMetadata serviceMetadata) {
        Map<MethodMetadata, MethodDescriptor<RequestType, ResponseType>> methodDescriptorsByMetadata = createMethodDescriptors(
                serviceMetadata
        );
        ServiceDescriptor serviceDescriptor = createServiceDescriptor(serviceMetadata, methodDescriptorsByMetadata.values());
        return createServerServiceDefinition(service, serviceDescriptor, methodDescriptorsByMetadata);
    }

    private <Request, Response> Map<MethodMetadata, MethodDescriptor<Request, Response>> createMethodDescriptors(
            ServiceMetadata serviceMetadata
    ) {
        Map<MethodMetadata, MethodDescriptor<Request, Response>> methodDescriptorsByMetadata = new HashMap<>(
                serviceMetadata.getMethods().size()
        );
        for (MethodMetadata methodMetadata : serviceMetadata.getMethods()) {
            methodDescriptorsByMetadata.put(methodMetadata, createMethodDescriptor(methodMetadata));
        }
        return methodDescriptorsByMetadata;
    }

    private <RequestType, ResponseType> MethodDescriptor<RequestType, ResponseType> createMethodDescriptor(MethodMetadata methodMetadata) {
        MethodDescriptor.MethodType methodType = MethodDescriptor.MethodType.valueOf(methodMetadata.getCallType().toString());
        return MethodDescriptor.<RequestType, ResponseType>newBuilder()
                .setType(methodType)
                .setFullMethodName(methodMetadata.getName())
                .setSampledToLocalTracing(true)
                .setRequestMarshaller(createMarshaller(methodMetadata.getRequestType()))
                .setResponseMarshaller(createMarshaller(methodMetadata.getResponseType()))
                .build();
    }

    private <MessageType> MessageMarshaller<MessageType> createMarshaller(Type messageType) {
        return messageMarshallerFactory.create(messageType);
    }

    private static <RequestType, ResponseType> ServiceDescriptor createServiceDescriptor(
            ServiceMetadata serviceMetadata,
            Iterable<MethodDescriptor<RequestType, ResponseType>> methodDescriptors
    ) {
        ServiceDescriptor.Builder serviceDescriptorBuilder = ServiceDescriptor.newBuilder(serviceMetadata.getName());
        for (MethodDescriptor<?, ?> methodDescriptor : methodDescriptors) {
            serviceDescriptorBuilder.addMethod(methodDescriptor);
        }
        return serviceDescriptorBuilder.build();
    }

    private static <RequestType, ResponseType> ServerServiceDefinition createServerServiceDefinition(
            Object service,
            ServiceDescriptor serviceDescriptor,
            Map<MethodMetadata, MethodDescriptor<RequestType, ResponseType>> methodDescriptorsByMetadata
    ) {
        ServerServiceDefinition.Builder serviceDefinitionBuilder = ServerServiceDefinition.builder(serviceDescriptor);

        for (Map.Entry<MethodMetadata, MethodDescriptor<RequestType, ResponseType>> entry : methodDescriptorsByMetadata.entrySet()) {
            addServiceDefinitionMethod(serviceDefinitionBuilder, service, entry.getKey(), entry.getValue());
        }

        return serviceDefinitionBuilder.build();
    }

    private static <RequestType, ResponseType> void addServiceDefinitionMethod(
            ServerServiceDefinition.Builder builder,
            Object service,
            MethodMetadata methodMetadata,
            MethodDescriptor<RequestType, ResponseType> methodDescriptor
    ) {
        builder.addMethod(methodDescriptor, createServerCallHandler(service, methodMetadata));
    }

    private static <RequestType, ResponseType> ServerCallHandler<RequestType, ResponseType> createServerCallHandler(
            Object service,
            MethodMetadata methodMetadata
    ) {
        MethodType callType = methodMetadata.getCallType();
        Method method = methodMetadata.getMethod();
        ServerCallHandlerBuilder<RequestType, ResponseType> handlerBuilder = new ServerCallHandlerBuilder<>();
        handlerBuilder.service(service);
        handlerBuilder.callType(callType);
        handlerBuilder.method(method);
        return handlerBuilder.build();
    }
}
