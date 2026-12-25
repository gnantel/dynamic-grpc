package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.GrpcMethod;
import com.google.common.reflect.TypeToken;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Uses the public methods visible on a service or client contract so Java resolves overrides and diamonds. Unrelated parents can still
 * expose competing declarations for one Java signature or protobuf RPC.
 */
final class InterfaceMethodDiscovery {
    private final ServiceMetadata service;
    private final TypeToken<?> contract;
    private final Map<Signature, Method> declarations = new HashMap<>();

    InterfaceMethodDiscovery(ServiceMetadata service) {
        this.service = service;
        contract = TypeToken.of(service.getType());
    }

    void discoverClientMethods() {
        for (Method method : instanceMethods()) {
            GrpcMethod rpc = method.getAnnotation(GrpcMethod.class);
            ClientContractValidator.validateMethod(method, rpc);
            register(method, rpc);
        }
        rejectDuplicateRpcNames();
        ClientContractValidator.validateMessages(service);
    }

    private List<Method> instanceMethods() {
        return Arrays.stream(service.getType().getMethods()).filter(Predicate.not(InterfaceMethodDiscovery::isStaticOrBridge)).toList();
    }

    private static boolean isStaticOrBridge(Method method) {
        return method.isBridge() || Modifier.isStatic(method.getModifiers());
    }

    private void register(Method method, GrpcMethod rpc) {
        Method previous = declarations.put(signature(method), method);
        if (previous != null) {
            throw conflict(method.getName(), previous, method);
        }
        service.addMethod(new MethodMetadata(method, service, rpc));
    }

    private Signature signature(Method method) {
        var parameters = Arrays.stream(method.getGenericParameterTypes()).map(contract::resolveType).toList();
        return new Signature(method.getName(), parameters);
    }

    private static IllegalArgumentException conflict(String name, Method first, Method second) {
        return new IllegalArgumentException("Conflicting RPC declarations for " + name + ": " + first + " and " + second);
    }

    private void rejectDuplicateRpcNames() {
        for (var methods : service.methodsByRpcName().values()) {
            if (methods.size() > 1) {
                MethodMetadata first = methods.get(0);
                throw conflict(first.getName(), first.getMethod(), methods.get(1).getMethod());
            }
        }
    }

    void discoverServerMethods() {
        for (Method method : instanceMethods()) {
            GrpcMethod rpc = method.getAnnotation(GrpcMethod.class);
            if (rpc != null) {
                method.setAccessible(true);
                register(method, rpc);
            }
        }
        rejectDuplicateRpcNames();
    }

    private record Signature(String name, List<TypeToken<?>> parameters) {
    }
}
