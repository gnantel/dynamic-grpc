package com.gerardnantel.grpc.spring;

import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.gerardnantel.grpc.service.RpcServiceFactory;
import io.grpc.BindableService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.grpc.server.autoconfigure.GrpcServerAutoConfiguration;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

/**
 * Integrates dynamic-grpc service discovery and explicitly imported clients with Spring Boot's gRPC auto-configuration.
 *
 * <p>
 * Dynamic services coexist with ordinary {@link BindableService} beans. Clients use an application-provided {@link ProtoMapper} or a
 * default mapper configured with the optional {@link ProtoSchema} bean.
 *
 * <p>
 * Applications normally enable this configuration by adding the {@code dynamic-grpc-spring} dependency rather than importing or
 * instantiating the class directly.
 */
@AutoConfiguration(before = GrpcServerAutoConfiguration.class)
@Import({ServiceConfiguration.class, MessageConfiguration.class, FieldConfiguration.class})
public class ProtoMapperAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    ProtoMapper protoMapper(ObjectProvider<ProtoSchema> schemaProvider) {
        ProtoSchema schema = schemaProvider.getIfAvailable();
        return schema == null ? new ProtoMapper() : new ProtoMapper(schema);
    }

    @Bean
    @ConditionalOnMissingBean
    DynamicGrpcStubFactory dynamicGrpcStubFactory(ProtoMapper mapper) {
        return new DynamicGrpcStubFactory(mapper);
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
