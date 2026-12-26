package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.GrpcClient;
import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.MethodType;
import com.gerardnantel.grpc.message.ClientMessageValidator;
import com.google.common.reflect.TypeToken;
import io.grpc.stub.StreamObserver;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Iterator;
import org.apache.commons.lang3.Validate;

/** Resolves client signatures while keeping shared service interfaces callable by observer-based server implementations. */
final class ClientContractValidator {
    private ClientContractValidator() {
    }

    static void validate(Class<?> type) {
        Validate.isTrue(type.isInterface(), "Expected a client interface, got %s", type);
        if (type.isSealed() || type.isHidden()) {
            throw new IllegalArgumentException("Cannot proxy sealed or hidden client interface " + type.getName());
        }
    }

    static MethodMetadata resolveMethod(ServiceMetadata service, Method method) {
        GrpcMethod rpc = method.getAnnotation(GrpcMethod.class);
        Validate.isTrue(rpc != null, "Missing @GrpcMethod on %s", method);
        if (isBlocking(method, rpc.type())) {
            return blockingMethod(service, method, rpc);
        }
        validateObserverParameters(method, rpc);
        return new MethodMetadata(method, service, rpc);
    }

    static boolean isBlocking(Method method, MethodType type) {
        return method.getParameterCount() == 1 && (type == MethodType.UNARY || type == MethodType.SERVER_STREAMING);
    }

    private static MethodMetadata blockingMethod(ServiceMetadata service, Method method, GrpcMethod rpc) {
        Validate.isTrue(
                service.getType().isAnnotationPresent(GrpcClient.class),
                "Shared services require a StreamObserver response parameter: %s",
                method
        );
        Type response = method.getGenericReturnType();
        if (rpc.type() == MethodType.SERVER_STREAMING) {
            response = iteratorElement(service, method);
        }
        return new MethodMetadata(method, service, rpc, method.getGenericParameterTypes()[0], response);
    }

    private static Type iteratorElement(ServiceMetadata service, Method method) {
        Type result = TypeToken.of(service.getType()).resolveType(method.getGenericReturnType()).getType();
        if (result instanceof ParameterizedType iterator && iterator.getRawType() == Iterator.class) {
            return iterator.getActualTypeArguments()[0];
        }
        throw new IllegalArgumentException("Expected Iterator<Response> for blocking server streaming: " + method);
    }

    private static void validateObserverParameters(Method method, GrpcMethod rpc) {
        switch (rpc.type()) {
            case UNARY, SERVER_STREAMING -> Validate.isTrue(
                    hasResponseObserver(method, 2),
                    "Expected void method(Request, StreamObserver<Response>): %s",
                    method
            );
            case CLIENT_STREAMING, BIDI_STREAMING -> Validate.isTrue(
                    hasResponseObserver(method, 1),
                    "Expected StreamObserver<Request> method(StreamObserver<Response>): %s",
                    method
            );
        }
    }

    private static boolean hasResponseObserver(Method method, int parameterCount) {
        return method.getParameterCount() == parameterCount && method.getParameterTypes()[parameterCount - 1] == StreamObserver.class;
    }

    static void validateMessages(ServiceMetadata service) {
        Validate.notEmpty(service.getMethods(), "No RPC methods on %s", service.getType());
        for (MethodMetadata method : service.getMethods()) {
            ClientMessageValidator.validateRoot(method.getRequestType(), method.getMethod());
            ClientMessageValidator.validateRoot(method.getResponseType(), method.getMethod());
        }
    }
}
