package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.MethodType;
import io.grpc.stub.StreamObserver;

import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;

/** Describes a dynamically bound gRPC method and its message types. */
public class MethodMetadata {
    private final Method method;
    private final String name;
    private final MethodType callType;
    private final Type requestType;
    private final Type responseType;

    MethodMetadata(ServiceMetadata serviceMetadata, Method method, GrpcMethod annotation) {
        this.method = method;
        // TODO: Validate method metadata. Ensure that signature matches the expected for the method call callType.
        name = determineMethodName(serviceMetadata, method, annotation);
        callType = annotation.type();
        requestType = determineRequestType(method, callType);
        responseType = determineResponseType(method, callType);
    }

    private static String determineMethodName(ServiceMetadata serviceMetadata, Method method, GrpcMethod annotation) {
        String shortName = determineShortMethodName(method, annotation);
        return serviceMetadata.getName() + "/" + shortName;
    }

    private static String determineShortMethodName(Method method, GrpcMethod annotation) {
        if (StringUtils.isNotBlank(annotation.name())) {
            return annotation.name();
        }
        return StringUtils.capitalize(method.getName());
    }

    private static Type determineRequestType(Method method, MethodType callType) {
        switch (callType) {
            case UNARY:
            case SERVER_STREAMING:
                // Methods are of the form void method(RequestType, StreamObserver<ResponseType>)
                Validate.isTrue(
                        method.getReturnType() == Void.TYPE,
                        "Expected void return type for unary or server streaming method"
                );

                Type[] parameterTypes = method.getGenericParameterTypes();
                Validate.isTrue(
                        parameterTypes.length > 0, "Missing request argument to unary or server streaming method");
                return parameterTypes[0];
            case CLIENT_STREAMING:
            case BIDI_STREAMING:
                // Methods are of the form StreamObserver<RequestType> method(StreamObserver<ResponseType>)
                Validate.isTrue(
                        method.getReturnType() == StreamObserver.class,
                        "Expected request observer as client or bidi streaming method return type"
                );
                return getStreamObserverTypeArgument(method.getGenericReturnType());
            default:
                throw new IllegalStateException("Unhandled RPC method call type " + callType);
        }
    }

    private static Type determineResponseType(Method method, MethodType callType) {
        Type[] parameterTypes = method.getGenericParameterTypes();

        switch (callType) {
            case UNARY:
            case SERVER_STREAMING:
                // Methods are of the form void method(RequestType, StreamObserver<ResponseType>)
                Validate.isTrue(
                        parameterTypes.length > 1,
                        "Missing response observer argument to unary or server streaming method"
                );
                return getStreamObserverTypeArgument(parameterTypes[1]);
            case CLIENT_STREAMING:
            case BIDI_STREAMING:
                // Methods are of the form StreamObserver<RequestType> method(StreamObserver<ResponseType>)
                Validate.isTrue(
                        parameterTypes.length > 0,
                        "Missing response observer argument to client or bidi streaming method"
                );
                return getStreamObserverTypeArgument(parameterTypes[0]);
            default:
                throw new IllegalStateException("Unhandled RPC method call type " + callType);
        }
    }

    private static Type getStreamObserverTypeArgument(Type type) {
        Validate.isTrue(type instanceof ParameterizedType, "Expected a parameterized StreamObserver");
        ParameterizedType parameterizedType = (ParameterizedType) type;
        Class<?> rawType = (Class<?>) parameterizedType.getRawType();
        Validate.isTrue(
                StreamObserver.class.isAssignableFrom(rawType),
                "First parameter of client or bidi streaming method is expected to be a StreamObserver"
        );
        return parameterizedType.getActualTypeArguments()[0];
    }

    Method getMethod() {
        return method;
    }

    String getName() {
        return name;
    }

    MethodType getCallType() {
        return callType;
    }

    public Type getRequestType() {
        return requestType;
    }

    public Type getResponseType() {
        return responseType;
    }
}
