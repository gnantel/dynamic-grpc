package com.gerardnantel.grpc.service;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

import io.grpc.MethodDescriptor;
import io.grpc.ServerCallHandler;
import io.grpc.ServerServiceDefinition;
import io.grpc.ServiceDescriptor;

import com.gerardnantel.grpc.message.MessageMarshallerFactory;
import com.gerardnantel.grpc.message.MessageMarshaller;

public class ServerServiceDefinitionFactory {
    private final MessageMarshallerFactory messageMarshallerFactory;

    ServerServiceDefinitionFactory(MessageMarshallerFactory messageMarshallerFactory) {
        this.messageMarshallerFactory = messageMarshallerFactory;
    }

    public <RequestType, ResponseType> ServerServiceDefinition create(Object service, ServiceMetadata serviceMetadata) {
        Map<MethodMetadata, MethodDescriptor<RequestType, ResponseType>> methodDescriptorsByMetadata = createMethodDescriptors(serviceMetadata);
        ServiceDescriptor serviceDescriptor = createServiceDescriptor(serviceMetadata, methodDescriptorsByMetadata.values());
        return createServerServiceDefinition(service, serviceDescriptor, methodDescriptorsByMetadata);
    }

    private <RequestType, ResponseType> Map<MethodMetadata, MethodDescriptor<RequestType, ResponseType>> createMethodDescriptors(
            ServiceMetadata serviceMetadata) {
        Map<MethodMetadata, MethodDescriptor<RequestType, ResponseType>> methodDescriptorsByMetadata = new HashMap<>(serviceMetadata.getMethods().size());
        for (MethodMetadata methodMetadata : serviceMetadata.getMethods()) {
            methodDescriptorsByMetadata.put(methodMetadata, createMethodDescriptor(methodMetadata));
        }
        return methodDescriptorsByMetadata;
    }

    private <RequestType, ResponseType> MethodDescriptor<RequestType, ResponseType> createMethodDescriptor(
            MethodMetadata methodMetadata) {
        return MethodDescriptor.<RequestType, ResponseType>newBuilder()
                .setType(MethodDescriptor.MethodType.valueOf(methodMetadata.getCallType().toString()))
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
            Iterable<MethodDescriptor<RequestType, ResponseType>> methodDescriptors) {
        ServiceDescriptor.Builder serviceDescriptorBuilder = ServiceDescriptor.newBuilder(serviceMetadata.getName());
        for (MethodDescriptor<?, ?> methodDescriptor : methodDescriptors) {
            serviceDescriptorBuilder.addMethod(methodDescriptor);
        }
        return serviceDescriptorBuilder.build();
    }

    private static <RequestType, ResponseType> ServerServiceDefinition createServerServiceDefinition(Object service,
                                                                                                     ServiceDescriptor serviceDescriptor,
                                                                                                     Map<MethodMetadata, MethodDescriptor<RequestType, ResponseType>> methodDescriptorsByMetadata) {
        ServerServiceDefinition.Builder serviceDefinitionBuilder = ServerServiceDefinition.builder(serviceDescriptor);

        for (Map.Entry<MethodMetadata, MethodDescriptor<RequestType, ResponseType>> entry : methodDescriptorsByMetadata.entrySet()) {
            addServiceDefinitionMethod(serviceDefinitionBuilder, service, entry.getKey(), entry.getValue());
        }

        return serviceDefinitionBuilder.build();
    }

    private static <RequestType, ResponseType> void addServiceDefinitionMethod(ServerServiceDefinition.Builder builder,
                                                                               Object service,
                                                                               MethodMetadata methodMetadata,
                                                                               MethodDescriptor<RequestType, ResponseType> methodDescriptor) {
        ServerCallHandler<RequestType, ResponseType> serverCall = new ServerCallHandlerBuilder<RequestType, ResponseType>()
                .service(service)
                .callType(methodMetadata.getCallType())
                .method(methodMetadata.getMethod())
                .build();
        builder.addMethod(methodDescriptor, serverCall);
    }

}
