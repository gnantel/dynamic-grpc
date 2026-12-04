package com.gerardnantel.grpc.spring;

import com.gerardnantel.grpc.service.RpcServiceFactory;
import io.grpc.BindableService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.grpc.server.autoconfigure.GrpcServerAutoConfiguration;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

/**
 * Integrates dynamic-grpc service mapping with Spring Boot's gRPC server auto-configuration.
 *
 * <p>
 * Spring Boot loads this configuration from the dynamic-grpc Spring adapter. It discovers application beans annotated with
 * {@code com.gerardnantel.grpc.GrpcService}, maps them to bindable services, and supplies those services through Spring gRPC's discovery
 * extension while preserving ordinary {@link BindableService} beans.
 *
 * <p>
 * Applications normally enable this configuration by adding the {@code dynamic-grpc-spring} dependency rather than importing or
 * instantiating the class directly.
 */
@AutoConfiguration(before = GrpcServerAutoConfiguration.class)
@Import({ServiceConfiguration.class, MessageConfiguration.class, FieldConfiguration.class})
public class ProtoMapperAutoConfiguration {
    /**
     * Creates the auto-configuration instance used by Spring Boot.
     */
    public ProtoMapperAutoConfiguration() {
    }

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
