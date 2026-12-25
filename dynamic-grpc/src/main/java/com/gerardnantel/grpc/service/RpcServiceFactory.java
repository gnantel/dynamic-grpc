package com.gerardnantel.grpc.service;

import io.grpc.MethodDescriptor;
import io.grpc.ServerServiceDefinition;

/**
 * Binds a prepared RPC contract to the server instance that handles its calls.
 */
public final class RpcServiceFactory {
    private final RpcContractFactory contractFactory;

    public RpcServiceFactory(RpcContractFactory contractFactory) {
        this.contractFactory = contractFactory;
    }

    public RpcService create(Object service) {
        Class<?> contractType = ServiceContractResolver.resolve(service.getClass());
        RpcContract contract = contractFactory.createServerContract(ServiceMetadata.forServer(contractType));
        ServerServiceDefinition.Builder builder = ServerServiceDefinition.builder(contract.name());
        contract.methods().forEach((method, descriptor) -> bindMethod(builder, service, method, descriptor));
        return new RpcService(builder.build());
    }

    private static <Request, Response> void bindMethod(
            ServerServiceDefinition.Builder builder,
            Object service,
            MethodMetadata method,
            MethodDescriptor<Request, Response> descriptor
    ) {
        var handler = new ServerCallHandlerBuilder<Request, Response>()
                .service(service)
                .callType(method.getCallType())
                .method(method.getMethod())
                .build();
        builder.addMethod(descriptor, handler);
    }
}
