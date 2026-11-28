package com.gerardnantel.grpc.service;

import io.grpc.BindableService;
import io.grpc.ServerServiceDefinition;

@net.devh.boot.grpc.server.service.GrpcService
public class RpcService implements BindableService {
    private final ServerServiceDefinition serverServiceDefinition;

    RpcService(ServerServiceDefinition serverServiceDefinition) {
        this.serverServiceDefinition = serverServiceDefinition;
    }

    @Override
    public ServerServiceDefinition bindService() {
        return serverServiceDefinition;
    }
}
