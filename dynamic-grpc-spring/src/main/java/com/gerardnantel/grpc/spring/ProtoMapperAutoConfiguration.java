package com.gerardnantel.grpc.spring;

import net.devh.boot.grpc.server.autoconfigure.GrpcServerAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * Auto-configures dynamic protobuf mapping and gRPC service discovery.
 */
@Configuration
@AutoConfigureBefore(GrpcServerAutoConfiguration.class)
@Import({ServiceConfiguration.class, MessageConfiguration.class, FieldConfiguration.class})
public class ProtoMapperAutoConfiguration {
    @Bean
    static GrpcServiceDiscoverer grpcServiceDiscoverer(
            com.gerardnantel.grpc.service.RpcServiceFactory serviceFactory
    ) {
        return new GrpcServiceDiscoverer(serviceFactory);
    }
}
