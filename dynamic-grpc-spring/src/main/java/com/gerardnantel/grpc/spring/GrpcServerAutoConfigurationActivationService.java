package com.gerardnantel.grpc.spring;

import io.grpc.BindableService;
import io.grpc.ServerServiceDefinition;

/**
 * Satisfies Boot's early BindableService condition so its gRPC server starts for dynamically mapped services.
 *
 * Dynamic services do not become bindable until runtime discovery. {@link DynamicGrpcServiceDiscoverer} excludes this placeholder from
 * registration, so it activates auto-configuration without exposing an artificial gRPC service.
 */
class GrpcServerAutoConfigurationActivationService implements BindableService {
    @Override
    public ServerServiceDefinition bindService() {
        return ServerServiceDefinition.builder("dynamic-grpc.activation").build();
    }
}
