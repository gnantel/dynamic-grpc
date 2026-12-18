package com.gerardnantel.grpc.service;

import com.google.protobuf.Descriptors.MethodDescriptor;
import com.google.protobuf.Descriptors.ServiceDescriptor;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Validates one Java service against one protobuf service descriptor.
 */
final class ServiceValidator {
    private final ServiceMetadata javaService;
    private final RpcMethodSchemaValidatorFactory methodValidatorFactory;
    private final ServiceValidation validation;

    ServiceValidator(
            ServiceMetadata javaService,
            ServiceDescriptor protobufService,
            RpcMethodSchemaValidatorFactory methodValidatorFactory
    ) {
        this.javaService = javaService;
        this.methodValidatorFactory = methodValidatorFactory;
        validation = new ServiceValidation(javaService, protobufService);
    }

    void validate() {
        Map<String, List<MethodMetadata>> javaMethodsByRpcName = indexJavaMethodsByRpcName();
        validateJavaMethods(javaMethodsByRpcName);
        reportUnmappedProtobufMethods(javaMethodsByRpcName);
        validation.throwIfInvalid();
    }

    private Map<String, List<MethodMetadata>> indexJavaMethodsByRpcName() {
        Map<String, List<MethodMetadata>> methodsByRpcName = new LinkedHashMap<>();
        for (MethodMetadata javaMethod : javaService.getMethods()) {
            methodsByRpcName.computeIfAbsent(javaMethod.getRpcName(), unused -> new ArrayList<>()).add(javaMethod);
        }
        return methodsByRpcName;
    }

    private void validateJavaMethods(Map<String, List<MethodMetadata>> javaMethodsByRpcName) {
        for (Map.Entry<String, List<MethodMetadata>> entry : javaMethodsByRpcName.entrySet()) {
            reportDuplicateJavaMethods(entry.getKey(), entry.getValue());
            validateJavaMethods(entry.getValue());
        }
    }

    private void reportDuplicateJavaMethods(String protobufMethodName, List<MethodMetadata> javaMethods) {
        if (javaMethods.size() < 2) {
            return;
        }
        validation.addMismatch(
                validation.javaServiceLocation() + " maps Java methods " + javaMethodNames(javaMethods)
                        + " to duplicate protobuf RPC " + validation.protobufService().getFullName() + "." + protobufMethodName
        );
    }

    private static String javaMethodNames(List<MethodMetadata> javaMethods) {
        return javaMethods
                .stream()
                .map(method -> "'" + method.getMethod().getName() + "'")
                .collect(Collectors.joining(", "));
    }

    private void validateJavaMethods(List<MethodMetadata> javaMethods) {
        for (MethodMetadata javaMethod : javaMethods) {
            validateJavaMethod(javaMethod);
        }
    }

    private void validateJavaMethod(MethodMetadata javaMethod) {
        MethodDescriptor protobufMethod = validation.protobufService().findMethodByName(javaMethod.getRpcName());
        if (hasProtobufMethod(protobufMethod)) {
            methodValidatorFactory.create(javaMethod, protobufMethod, validation).validate();
        } else {
            reportMissingProtobufMethod(javaMethod);
        }
    }

    private static boolean hasProtobufMethod(MethodDescriptor protobufMethod) {
        return protobufMethod != null;
    }

    private void reportMissingProtobufMethod(MethodMetadata javaMethod) {
        validation.addMismatch(
                "Java service " + javaService.getType().getName() + " method " + javaMethod.getMethod().getName()
                        + " declares protobuf RPC " + javaMethod.getName() + " but descriptor "
                        + validation.protobufService().getFullName() + " contains no such method"
        );
    }

    private void reportUnmappedProtobufMethods(Map<String, List<MethodMetadata>> javaMethodsByRpcName) {
        for (MethodDescriptor protobufMethod : validation.protobufService().getMethods()) {
            if (!javaMethodsByRpcName.containsKey(protobufMethod.getName())) {
                validation.addMismatch(
                        validation.javaServiceLocation() + " has no Java method mapped to protobuf descriptor "
                                + protobufMethod.getFullName()
                );
            }
        }
    }
}
