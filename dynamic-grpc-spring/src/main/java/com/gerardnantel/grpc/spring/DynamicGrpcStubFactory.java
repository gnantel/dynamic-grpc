package com.gerardnantel.grpc.spring;

import com.gerardnantel.grpc.GrpcClient;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.mapper.ProtoMapper;
import io.grpc.ManagedChannel;
import java.util.function.Supplier;
import org.springframework.grpc.client.StubFactory;

/**
 * Binds explicitly imported Java contracts to channels supplied and managed by Spring gRPC. Select this factory with
 * {@code @ImportGrpcClients(types = MyClient.class, target = "my-service",
 * factory = DynamicGrpcStubFactory.class)}.
 */
public final class DynamicGrpcStubFactory implements StubFactory<Object> {
    private final ProtoMapper mapper;

    DynamicGrpcStubFactory(ProtoMapper mapper) {
        this.mapper = mapper;
    }

    /** Spring gRPC calls this method during registration, before the factory bean is instantiated. */
    public static boolean supports(Class<?> contract) {
        return contract.isInterface() && isDynamicContract(contract);
    }

    private static boolean isDynamicContract(Class<?> contract) {
        return contract.isAnnotationPresent(GrpcClient.class) || contract.isAnnotationPresent(GrpcService.class);
    }

    @Override
    public Object create(Supplier<ManagedChannel> channel, Class<?> contract) {
        return mapper.createClient(contract, channel.get());
    }
}
