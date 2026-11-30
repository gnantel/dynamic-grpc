package com.gerardnantel.grpc.spring;

import com.gerardnantel.grpc.ProtoMapper;
import net.devh.boot.grpc.server.autoconfigure.GrpcServerAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Auto-configures dynamic protobuf mapping and gRPC service discovery.
 */
@Configuration
@AutoConfigureBefore(GrpcServerAutoConfiguration.class)
public class ProtoMapperAutoConfiguration {
    @Bean
    static ProtoMapper protoMapper() {
        return new ProtoMapper();
    }

    @Bean
    static GrpcServiceDiscoverer grpcServiceDiscoverer(ProtoMapper protoMapper) {
        return new GrpcServiceDiscoverer(protoMapper);
    }
}
