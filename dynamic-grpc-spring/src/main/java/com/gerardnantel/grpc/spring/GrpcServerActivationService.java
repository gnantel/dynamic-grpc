package com.gerardnantel.grpc.spring;

import io.grpc.BindableService;
import io.grpc.ServerServiceDefinition;

/**
 * Activates Boot's gRPC server condition while dynamic services are supplied through the custom discoverer.
 */
class GrpcServerActivationService implements BindableService {
    @Override
    public ServerServiceDefinition bindService() {
        return ServerServiceDefinition.builder("dynamic-grpc.activation").build();
    }
}
