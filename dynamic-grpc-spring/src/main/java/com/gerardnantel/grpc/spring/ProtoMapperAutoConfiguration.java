package com.gerardnantel.grpc.spring;

import com.gerardnantel.grpc.service.RpcServiceFactory;
import io.grpc.BindableService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.grpc.server.autoconfigure.GrpcServerAutoConfiguration;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

/**
 * Auto-configures dynamic protobuf mapping and gRPC service discovery.
 */
@AutoConfiguration(before = GrpcServerAutoConfiguration.class)
@Import({ServiceConfiguration.class, MessageConfiguration.class, FieldConfiguration.class})
public class ProtoMapperAutoConfiguration {
    @Bean
    DynamicGrpcServiceDiscoverer grpcServiceDiscoverer(
            ApplicationContext applicationContext,
            RpcServiceFactory serviceFactory
    ) {
        return new DynamicGrpcServiceDiscoverer(applicationContext, serviceFactory);
    }

    @Bean
    BindableService grpcServerAutoConfigurationActivationService() {
        return new GrpcServerAutoConfigurationActivationService();
    }
}
