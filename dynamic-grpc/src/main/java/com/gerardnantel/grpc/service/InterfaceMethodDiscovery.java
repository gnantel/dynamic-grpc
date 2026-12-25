package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.GrpcMethod;
import com.google.common.reflect.TypeToken;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Uses the public methods visible on a service or client contract so Java resolves overrides and diamonds. Unrelated parents can still
 * expose competing declarations for one Java signature or protobuf RPC.
 */
final class InterfaceMethodDiscovery {
    private InterfaceMethodDiscovery() {
    }

    static void discover(ServiceMetadata service) {
        Map<Signature, Method> declarations = new HashMap<>();
        for (Method method : service.getType().getMethods()) {
            if (method.isBridge() || Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            discoverMethod(service, method, declarations);
        }
        rejectDuplicateRpcNames(service);
        if (service.isClient()) {
            ClientContractValidator.validateMessages(service);
        }
    }

    private static void discoverMethod(ServiceMetadata service, Method method, Map<Signature, Method> declarations) {
        GrpcMethod rpc = method.getAnnotation(GrpcMethod.class);
        if (service.isClient()) {
            ClientContractValidator.validateMethod(method, rpc);
        }
        if (rpc != null) {
            rejectDuplicateSignature(service.getType(), method, declarations);
            if (service.isServer()) {
                method.setAccessible(true);
            }
            service.addMethod(new MethodMetadata(method, service, rpc));
        }
    }

    private static void rejectDuplicateSignature(Class<?> contract, Method method, Map<Signature, Method> declarations) {
        Method previous = declarations.put(signature(contract, method), method);
        if (previous != null) {
            throw conflict(method.getName(), previous, method);
        }
    }

    private static Signature signature(Class<?> contract, Method method) {
        TypeToken<?> owner = TypeToken.of(contract);
        var parameters = Arrays.stream(method.getGenericParameterTypes()).map(owner::resolveType).toList();
        return new Signature(method.getName(), parameters);
    }

    private static IllegalArgumentException conflict(String name, Method first, Method second) {
        return new IllegalArgumentException("Conflicting RPC declarations for " + name + ": " + first + " and " + second);
    }

    private static void rejectDuplicateRpcNames(ServiceMetadata service) {
        for (var methods : service.methodsByRpcName().values()) {
            if (methods.size() > 1) {
                MethodMetadata first = methods.get(0);
                throw conflict(first.getName(), first.getMethod(), methods.get(1).getMethod());
            }
        }
    }

    private record Signature(String name, List<TypeToken<?>> parameters) {
    }
}
