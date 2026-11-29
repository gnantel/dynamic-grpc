package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.field.FieldMetadataFactory;
import com.gerardnantel.grpc.message.MessageMarshallerFactory;
import com.gerardnantel.grpc.message.MessageMetadataRegistry;
import com.gerardnantel.grpc.message.MessageParserRegistryPopulator;
import com.gerardnantel.grpc.message.MessageWriterRegistryPopulator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Provides Spring beans for dynamic gRPC service binding. */
@Configuration
public class ServiceConfiguration {
    @Bean
    public RpcServiceFactory serviceFactory(
            MessageMetadataRegistry messageMetadataRegistry,
            FieldMetadataFactory fieldMetadataFactory,
            MessageParserRegistryPopulator messageParserRegistryPopulator,
            MessageWriterRegistryPopulator messageWriterRegistryPopulator,
            ServerServiceDefinitionFactory serverServiceDefinitionFactory
    ) {
        return new RpcServiceFactory(
                messageMetadataRegistry,
                fieldMetadataFactory,
                messageParserRegistryPopulator,
                messageWriterRegistryPopulator,
                serverServiceDefinitionFactory
        );
    }

    @Bean
    public ServerServiceDefinitionFactory serverServiceDefinitionFactory(
            MessageMarshallerFactory messageMarshallerFactory
    ) {
        return new ServerServiceDefinitionFactory(messageMarshallerFactory);
    }
}
