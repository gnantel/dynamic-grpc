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
import java.util.concurrent.CompletableFuture;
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
        if (returnsResponse(method, rpc.type())) {
            return responseReturningMethod(service, method, rpc);
        }
        validateObserverParameters(method, rpc);
        return new MethodMetadata(method, service, rpc);
    }

    private static boolean returnsResponse(Method method, MethodType type) {
        return method.getParameterCount() == 1 && (type == MethodType.UNARY || type == MethodType.SERVER_STREAMING);
    }

    private static MethodMetadata responseReturningMethod(ServiceMetadata service, Method method, GrpcMethod rpc) {
        Validate.isTrue(
                service.getType().isAnnotationPresent(GrpcClient.class),
                "Shared services require a StreamObserver response parameter: %s",
                method
        );
        Type request = method.getGenericParameterTypes()[0];
        var result = TypeToken.of(service.getType()).resolveType(method.getGenericReturnType());
        if (rpc.type() == MethodType.SERVER_STREAMING) {
            Type response = wrappedResponse(result.getType(), Iterator.class, method);
            return new MethodMetadata(method, CallStyle.BLOCKING, service, rpc, request, response);
        }
        if (result.getRawType() == CompletableFuture.class) {
            Type response = wrappedResponse(result.getType(), CompletableFuture.class, method);
            return new MethodMetadata(method, CallStyle.FUTURE, service, rpc, request, response);
        }
        return new MethodMetadata(method, CallStyle.BLOCKING, service, rpc, request, result.getType());
    }

    private static Type wrappedResponse(Type result, Class<?> wrapper, Method method) {
        if (result instanceof ParameterizedType parameterized && parameterized.getRawType() == wrapper) {
            return parameterized.getActualTypeArguments()[0];
        }
        throw new IllegalArgumentException("Expected " + wrapper.getSimpleName() + "<Response> on " + method);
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
