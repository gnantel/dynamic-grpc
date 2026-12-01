package com.gerardnantel.grpc.spring;

import io.grpc.BindableService;
import io.grpc.ServerServiceDefinition;

/**
 * Delegates a dynamically mapped BindableService for Spring gRPC discovery.
 */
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
