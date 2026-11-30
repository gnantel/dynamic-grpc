package com.gerardnantel.grpc.spring;

import io.grpc.BindableService;
import io.grpc.ServerServiceDefinition;

/**
 * Exposes a dynamically bound service to the legacy Spring gRPC starter.
 */
@net.devh.boot.grpc.server.service.GrpcService
class SpringRpcService implements BindableService {
    private final BindableService delegate;

    SpringRpcService(BindableService delegate) {
        this.delegate = delegate;
    }

    @Override
    public ServerServiceDefinition bindService() {
        return delegate.bindService();
    }
}
