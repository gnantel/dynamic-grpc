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
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

/**
 * Dispatches RPCs by Java method. A call through a generic parent can reach a compiler-generated bridge, which carries the same RPC
 * annotation as the specialized override. Both must use the descriptor prepared for the concrete message types.
 */
final class RpcClientHandler extends AbstractInvocationHandler {
    private final Channel channel;
    private final Map<Method, Function<Object[], ?>> calls;

    RpcClientHandler(Channel channel, Class<?> type, RpcContract contract) {
        this.channel = channel;
        calls = indexMethods(type, contract);
    }

    private Map<Method, Function<Object[], ?>> indexMethods(Class<?> type, RpcContract contract) {
        Map<Method, Function<Object[], ?>> byMethod = new HashMap<>();
        contract.methods().forEach((method, descriptor) -> byMethod.put(method.getMethod(), bind(method, descriptor)));
        for (Method method : type.getMethods()) {
            if (method.isBridge()) {
                byMethod.put(method, byMethod.get(bridgeTarget(method, contract)));
            }
        }
        return byMethod;
    }

    @SuppressWarnings("unchecked")
    private Function<Object[], ?> bind(MethodMetadata method, MethodDescriptor<?, ?> descriptor) {
        var rpc = (MethodDescriptor<Object, Object>) descriptor;
        return switch (method.getCallStyle()) {
            case FUTURE -> bindFuture(rpc);
            case BLOCKING -> bindBlocking(rpc);
            case OBSERVER -> arguments -> invokeObserverRpc(rpc, arguments);
        };
    }

    private Function<Object[], CompletableFuture<Object>> bindFuture(MethodDescriptor<Object, Object> rpc) {
        return arguments -> UnaryFutureCall.start(channel.newCall(rpc, CallOptions.DEFAULT), arguments[0]);
    }

    private Function<Object[], Object> bindBlocking(MethodDescriptor<Object, Object> rpc) {
        return switch (rpc.getType()) {
            case UNARY -> arguments -> ClientCalls.blockingUnaryCall(channel, rpc, CallOptions.DEFAULT, arguments[0]);
            case SERVER_STREAMING -> arguments -> ClientCalls.blockingServerStreamingCall(channel, rpc, CallOptions.DEFAULT, arguments[0]);
            default -> throw new IllegalArgumentException("Unsupported blocking RPC: " + rpc.getFullMethodName());
        };
    }

    @SuppressWarnings("unchecked")
    private Object invokeObserverRpc(MethodDescriptor<Object, Object> descriptor, Object[] arguments) {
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

    private static Method bridgeTarget(Method bridge, RpcContract contract) {
        GrpcMethod rpc = bridge.getAnnotation(GrpcMethod.class);
        if (rpc == null) {
            throw new IllegalArgumentException("Missing @GrpcMethod on bridge " + bridge);
        }
        String name = MethodMetadata.determineRpcName(bridge, rpc);
        for (var method : contract.methods().keySet()) {
            if (method.getRpcName().equals(name)) {
                return method.getMethod();
            }
        }
        throw new IllegalArgumentException("Cannot resolve bridge method " + bridge);
    }

    @Override
    protected Object handleInvocation(Object proxy, Method method, Object[] arguments) {
        return calls.get(method).apply(arguments);
    }
}
