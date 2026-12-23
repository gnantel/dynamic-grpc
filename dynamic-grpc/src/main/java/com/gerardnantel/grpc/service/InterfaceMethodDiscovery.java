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
 * Uses the public methods visible on a shared contract so Java resolves overrides and diamonds. Unrelated parents can still expose
 * competing declarations for one Java signature or protobuf RPC.
 */
final class InterfaceMethodDiscovery {
    private InterfaceMethodDiscovery() {
    }

    static void discover(ServiceMetadata service) {
        Map<Signature, Method> declarations = new HashMap<>();
        for (Method method : service.getType().getMethods()) {
            if (isRpc(method)) {
                registerRpc(service, method, declarations);
            }
        }
        rejectDuplicateRpcNames(service);
    }

    private static boolean isRpc(Method method) {
        return method.isAnnotationPresent(GrpcMethod.class) && isInstanceMethod(method) && isNonBridgeMethod(method);
    }

    private static boolean isInstanceMethod(Method method) {
        return !Modifier.isStatic(method.getModifiers());
    }

    private static boolean isNonBridgeMethod(Method method) {
        return !method.isBridge();
    }

    private static void registerRpc(ServiceMetadata service, Method method, Map<Signature, Method> declarations) {
        Method previous = declarations.put(signature(service.getType(), method), method);
        if (previous != null) {
            throw conflict(method.getName(), previous, method);
        }
        method.setAccessible(true);
        service.addMethod(new MethodMetadata(method, service, method.getAnnotation(GrpcMethod.class)));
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
