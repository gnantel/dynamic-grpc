package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.MethodType;
import io.grpc.ServerCallHandler;
import io.grpc.stub.ServerCalls;
import io.grpc.stub.StreamObserver;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Builds gRPC call handlers that invoke annotated Java service methods.
 */
class ServerCallHandlerBuilder<RequestType, ResponseType> {
    private Object service;
    private MethodType callType;
    private Method method;

    ServerCallHandlerBuilder<RequestType, ResponseType> service(Object service) {
        this.service = service;
        return this;
    }

    ServerCallHandlerBuilder<RequestType, ResponseType> callType(MethodType callType) {
        this.callType = callType;
        return this;
    }

    ServerCallHandlerBuilder<RequestType, ResponseType> method(Method method) {
        this.method = method;
        return this;
    }

    ServerCallHandler<RequestType, ResponseType> build() {
        switch (callType) {
            case UNARY:
                return asyncUnaryCall();
            case SERVER_STREAMING:
                return asyncServerStreamingCall();
            case CLIENT_STREAMING:
                return asyncClientStreamingCall();
            case BIDI_STREAMING:
                return asyncBidiStreamingCall();
        }

        throw new IllegalStateException(
                "Unhandled or unknown RPC method type "
                        + callType
        );
    }

    private ServerCallHandler<RequestType, ResponseType> asyncUnaryCall() {
        return ServerCalls.asyncUnaryCall(this::unaryRequestInvocation);
    }

    private ServerCallHandler<RequestType, ResponseType> asyncServerStreamingCall() {
        return ServerCalls.asyncServerStreamingCall(this::unaryRequestInvocation);
    }

    private void unaryRequestInvocation(RequestType request, StreamObserver<ResponseType> responseObserver) {
        try {
            method.invoke(service, request, responseObserver);
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new IllegalStateException("Error invoking RPC method", e);
        }
    }

    private ServerCallHandler<RequestType, ResponseType> asyncClientStreamingCall() {
        return ServerCalls.asyncClientStreamingCall(this::requestObserverInvocation);
    }

    private ServerCallHandler<RequestType, ResponseType> asyncBidiStreamingCall() {
        return ServerCalls.asyncBidiStreamingCall(this::requestObserverInvocation);
    }

    @SuppressWarnings("unchecked")
    private StreamObserver<RequestType> requestObserverInvocation(StreamObserver<ResponseType> responseObserver) {
        try {
            return (StreamObserver<RequestType>) method.invoke(service, responseObserver);
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new IllegalStateException("Error invoking RPC method", e);
        }
    }
}
