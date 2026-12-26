package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.MethodType;
import com.google.common.reflect.TypeToken;
import io.grpc.stub.StreamObserver;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;

/**
 * Describes a dynamically bound gRPC method and its message types.
 */
public class MethodMetadata {
    private final Method method;
    private final CallStyle callStyle;
    private final String name;
    private final String rpcName;
    private final MethodType callType;
    private final Type requestType;
    private final Type responseType;

    MethodMetadata(Method method, ServiceMetadata serviceMetadata, GrpcMethod annotation) {
        this(
                method,
                CallStyle.OBSERVER,
                serviceMetadata,
                annotation,
                determineRequestType(method, annotation.type()),
                determineResponseType(method, annotation.type())
        );
    }

    MethodMetadata(
            Method method,
            CallStyle callStyle,
            ServiceMetadata serviceMetadata,
            GrpcMethod annotation,
            Type request,
            Type response
    ) {
        this.method = method;
        this.callStyle = callStyle;
        rpcName = determineRpcName(method, annotation);
        name = serviceMetadata.getName() + "/" + rpcName;
        callType = annotation.type();
        requestType = resolveMessageType(serviceMetadata.getType(), request);
        responseType = resolveMessageType(serviceMetadata.getType(), response);
    }

    static String determineRpcName(Method method, GrpcMethod annotation) {
        if (StringUtils.isNotBlank(annotation.name())) {
            return annotation.name();
        }
        return StringUtils.capitalize(method.getName());
    }

    private Type resolveMessageType(Class<?> contract, Type messageType) {
        if (method.getDeclaringClass() == contract) {
            return messageType;
        }
        return TypeToken.of(contract).resolveType(messageType).getType();
    }

    private static Type determineRequestType(Method method, MethodType callType) {
        switch (callType) {
            case UNARY:
            case SERVER_STREAMING:
                // Methods are of the form void method(RequestType, StreamObserver<ResponseType>)
                Validate.isTrue(method.getReturnType() == Void.TYPE, "Expected void return type for unary or server streaming method");

                Type[] parameterTypes = method.getGenericParameterTypes();
                Validate.isTrue(parameterTypes.length > 0, "Missing request argument to unary or server streaming method");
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

    private static Type determineResponseType(Method method, MethodType callType) {
        Type[] parameterTypes = method.getGenericParameterTypes();

        switch (callType) {
            case UNARY:
            case SERVER_STREAMING:
                // Methods are of the form void method(RequestType, StreamObserver<ResponseType>)
                Validate.isTrue(parameterTypes.length > 1, "Missing response observer argument to unary or server streaming method");
                return getStreamObserverTypeArgument(parameterTypes[1]);
            case CLIENT_STREAMING:
            case BIDI_STREAMING:
                // Methods are of the form StreamObserver<RequestType> method(StreamObserver<ResponseType>)
                Validate.isTrue(parameterTypes.length > 0, "Missing response observer argument to client or bidi streaming method");
                return getStreamObserverTypeArgument(parameterTypes[0]);
            default:
                throw new IllegalStateException("Unhandled RPC method call type " + callType);
        }
    }

    Method getMethod() {
        return method;
    }

    CallStyle getCallStyle() {
        return callStyle;
    }

    String getName() {
        return name;
    }

    String getRpcName() {
        return rpcName;
    }

    MethodType getCallType() {
        return callType;
    }

    io.grpc.MethodDescriptor.MethodType getGrpcCallType() {
        return io.grpc.MethodDescriptor.MethodType.valueOf(callType.name());
    }

    public Type getRequestType() {
        return requestType;
    }

    public Type getResponseType() {
        return responseType;
    }
}
