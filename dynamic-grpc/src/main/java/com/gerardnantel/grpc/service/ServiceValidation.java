package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.schema.SchemaValidation;
import com.google.protobuf.Descriptors.MethodDescriptor;
import com.google.protobuf.Descriptors.ServiceDescriptor;

/**
 * Holds diagnostics and locations shared by one service schema validation.
 */
final class ServiceValidation {
    private final ServiceMetadata javaService;
    private final ServiceDescriptor protobufService;
    private final SchemaValidation diagnostics = new SchemaValidation("Service schema validation failed");

    ServiceValidation(ServiceMetadata javaService, ServiceDescriptor protobufService) {
        this.javaService = javaService;
        this.protobufService = protobufService;
    }

    String javaServiceLocation() {
        return "Java service " + javaService.getType().getName() + " mapped to protobuf service " + javaService.getName();
    }

    String javaMethodLocation(MethodMetadata javaMethod, MethodDescriptor protobufMethod) {
        return "Java service " + javaService.getType().getName() + " method " + javaMethod.getMethod().getName()
                + " mapped to protobuf descriptor " + protobufMethod.getFullName();
    }

    ServiceDescriptor protobufService() {
        return protobufService;
    }

    void addMismatch(String mismatch) {
        diagnostics.addMismatch(mismatch);
    }

    void throwIfInvalid() {
        diagnostics.throwIfInvalid();
    }
}
