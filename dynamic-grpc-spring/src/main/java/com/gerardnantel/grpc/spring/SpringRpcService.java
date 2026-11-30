package com.gerardnantel.grpc.spring;

import io.grpc.BindableService;
import io.grpc.ServerServiceDefinition;
import com.gerardnantel.grpc.service.RpcServiceFactory;

/**
 * Adapts an annotated dynamic service to Spring gRPC's BindableService contract.
 */
class SpringRpcService implements BindableService {
    private final BindableService delegate;

    SpringRpcService(RpcServiceFactory serviceFactory, Object service) {
        delegate = serviceFactory.create(service);
    }

    @Override
    public ServerServiceDefinition bindService() {
        return delegate.bindService();
    }
}
