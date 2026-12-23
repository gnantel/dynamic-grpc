package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import java.lang.reflect.Method;
import java.util.List;
import org.apache.commons.lang3.ClassUtils;

/**
 * Selects a single owner for the wire mapping. An implementation cannot change the declarations that callers see on a shared contract.
 */
final class ServiceContractResolver {
    private ServiceContractResolver() {
    }

    static Class<?> resolve(Class<?> implementation) {
        List<Class<?>> contracts = ClassUtils.getAllInterfaces(implementation)
                .stream()
                .filter(type -> type.isAnnotationPresent(GrpcService.class))
                .toList();
        if (contracts.isEmpty()) {
            return implementation;
        }
        if (contracts.size() > 1) {
            throw new IllegalArgumentException(implementation.getName() + " implements multiple @GrpcService interfaces: " + contracts);
        }
        Class<?> contract = contracts.get(0);
        rejectImplementationAnnotations(implementation, contract);
        return contract;
    }

    private static void rejectImplementationAnnotations(Class<?> implementation, Class<?> contract) {
        for (Class<?> type : ClassUtils.hierarchy(implementation)) {
            if (type.isAnnotationPresent(GrpcService.class)) {
                throw mixedDeclarations(type.getName(), "@GrpcService", contract);
            }
            rejectMethodAnnotations(type, contract);
        }
    }

    private static IllegalArgumentException mixedDeclarations(String location, String annotation, Class<?> contract) {
        return new IllegalArgumentException(
                location + " declares " + annotation + "; declare gRPC annotations only on the shared contract "
                        + contract.getName()
        );
    }

    private static void rejectMethodAnnotations(Class<?> type, Class<?> contract) {
        for (Method method : type.getDeclaredMethods()) {
            if (method.isAnnotationPresent(GrpcMethod.class)) {
                throw mixedDeclarations(method.toString(), "@GrpcMethod", contract);
            }
        }
    }
}
