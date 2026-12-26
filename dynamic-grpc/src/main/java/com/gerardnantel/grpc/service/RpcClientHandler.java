package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.GrpcMethod;
import com.google.common.reflect.AbstractInvocationHandler;
import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.MethodDescriptor;
import io.grpc.stub.ClientCalls;
import io.grpc.stub.StreamObserver;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Dispatches RPCs by Java method. A call through a generic parent can reach a compiler-generated bridge, which carries the same RPC
 * annotation as the specialized override. Both must use the descriptor prepared for the concrete message types.
 */
final class RpcClientHandler extends AbstractInvocationHandler {
    private final Channel channel;
    private final Map<Method, MethodDescriptor<?, ?>> descriptors;

    RpcClientHandler(Channel channel, Class<?> type, RpcContract contract) {
        this.channel = channel;
        descriptors = indexMethods(type, contract);
    }

    private static Map<Method, MethodDescriptor<?, ?>> indexMethods(Class<?> type, RpcContract contract) {
        Map<Method, MethodDescriptor<?, ?>> byMethod = new HashMap<>();
        contract.methods().forEach((method, descriptor) -> byMethod.put(method.getMethod(), descriptor));
        for (Method method : type.getMethods()) {
            if (method.isBridge()) {
                byMethod.put(method, bridgeDescriptor(method, contract));
            }
        }
        return byMethod;
    }

    private static MethodDescriptor<?, ?> bridgeDescriptor(Method bridge, RpcContract contract) {
        GrpcMethod rpc = bridge.getAnnotation(GrpcMethod.class);
        if (rpc == null) {
            throw new IllegalArgumentException("Missing @GrpcMethod on bridge " + bridge);
        }
        String name = MethodMetadata.determineRpcName(bridge, rpc);
        for (var entry : contract.methods().entrySet()) {
            if (entry.getKey().getRpcName().equals(name)) {
                return entry.getValue();
            }
        }
        throw new IllegalArgumentException("Cannot resolve bridge method " + bridge);
    }

    @Override
    @SuppressWarnings("unchecked")
    protected Object handleInvocation(Object proxy, Method method, Object[] arguments) {
        MethodDescriptor<Object, Object> descriptor = (MethodDescriptor<Object, Object>) descriptors.get(method);
        StreamObserver<Object> responses = (StreamObserver<Object>) arguments[arguments.length - 1];
        Object request = descriptor.getType().clientSendsOneMessage() ? arguments[0] : null;
        return invokeRpc(descriptor, request, responses);
    }

    private <Request, Response> StreamObserver<Request> invokeRpc(
            MethodDescriptor<Request, Response> descriptor,
            Request request,
            StreamObserver<Response> responses
    ) {
        var call = channel.newCall(descriptor, CallOptions.DEFAULT);
        return switch (descriptor.getType()) {
            case UNARY -> {
                ClientCalls.asyncUnaryCall(call, request, responses);
                yield null;
            }
            case SERVER_STREAMING -> {
                ClientCalls.asyncServerStreamingCall(call, request, responses);
                yield null;
            }
            case CLIENT_STREAMING -> ClientCalls.asyncClientStreamingCall(call, responses);
            case BIDI_STREAMING -> ClientCalls.asyncBidiStreamingCall(call, responses);
            case UNKNOWN -> throw new IllegalArgumentException("Unknown RPC type for " + descriptor.getFullMethodName());
        };
    }
}
