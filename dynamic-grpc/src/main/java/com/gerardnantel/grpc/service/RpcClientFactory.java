package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.GrpcClient;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.IGrpcClient;
import io.grpc.Channel;
import java.lang.reflect.Proxy;
import org.apache.commons.lang3.Validate;

/** Binds an independent or shared client interface to a caller-owned channel without opening an RPC. */
public final class RpcClientFactory {
    private final RpcContractFactory contractFactory;

    public RpcClientFactory(RpcContractFactory contractFactory) {
        this.contractFactory = contractFactory;
    }

    public <Client> Client create(Class<Client> type, Channel channel) {
        ClientContractValidator.validate(type);
        ServiceMetadata service = ServiceMetadata.forClient(type, serviceName(type));
        RpcContract contract = contractFactory.createClientContract(service);
        return createProxy(type, channel, contract);
    }

    private static String serviceName(Class<?> type) {
        GrpcClient client = type.getAnnotation(GrpcClient.class);
        GrpcService service = type.getAnnotation(GrpcService.class);
        Validate.isTrue(hasSingleAnnotation(client, service), "%s must declare exactly one of @GrpcClient or @GrpcService", type);
        return client == null ? service.name() : client.name();
    }

    private static boolean hasSingleAnnotation(GrpcClient client, GrpcService service) {
        return (client == null) != (service == null);
    }

    private static <Client> Client createProxy(Class<Client> type, Channel channel, RpcContract contract) {
        Class<?>[] interfaces = {type, IGrpcClient.class};
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), interfaces, new RpcClientHandler(channel, type, contract)));
    }
}
