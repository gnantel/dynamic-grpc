package com.gerardnantel.grpc;

import net.devh.boot.grpc.server.autoconfigure.GrpcServerAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import com.gerardnantel.grpc.field.FieldConfiguration;
import com.gerardnantel.grpc.message.MessageConfiguration;
import com.gerardnantel.grpc.service.RpcServiceFactory;
import com.gerardnantel.grpc.service.ServiceConfiguration;

@Configuration
@AutoConfigureBefore(GrpcServerAutoConfiguration.class)
@Import({
        ServiceConfiguration.class,
        MessageConfiguration.class,
        FieldConfiguration.class
})
public class ProtoMapperAutoConfiguration {
    @Bean
    public static GrpcServiceDiscoverer grpcServiceDiscoverer(RpcServiceFactory serviceFactory) {
        return new GrpcServiceDiscoverer(serviceFactory);
    }
}
