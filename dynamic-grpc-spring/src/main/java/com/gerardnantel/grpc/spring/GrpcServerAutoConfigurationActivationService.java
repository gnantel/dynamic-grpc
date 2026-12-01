package com.gerardnantel.grpc.spring;

import io.grpc.BindableService;
import io.grpc.ServerServiceDefinition;

/**
 * Gives Spring Boot the BindableService bean it requires before enabling gRPC server auto-configuration.
 *
 * Dynamic-grpc services begin as annotated POJOs, not BindableService beans. Boot evaluates its condition before Spring gRPC invokes
 * {@link DynamicGrpcServiceDiscoverer}, so without this bean Boot skips the server auto-configuration, creates no server lifecycle, and
 * never asks the discoverer for the dynamically mapped services. This placeholder makes that condition pass. The discoverer then filters it
 * out and returns the real dynamic and ordinary Spring gRPC services, so this placeholder is never exposed by the server.
 */
class GrpcServerAutoConfigurationActivationService implements BindableService {
    @Override
    public ServerServiceDefinition bindService() {
        return ServerServiceDefinition.builder("dynamic-grpc.activation").build();
    }
}
