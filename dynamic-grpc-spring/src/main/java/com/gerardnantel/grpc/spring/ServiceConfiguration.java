package com.gerardnantel.grpc.spring;

import com.gerardnantel.grpc.field.FieldMetadataFactory;
import com.gerardnantel.grpc.message.MessageMarshallerFactory;
import com.gerardnantel.grpc.message.MessageMetadataRegistry;
import com.gerardnantel.grpc.message.MessageParserRegistryPopulator;
import com.gerardnantel.grpc.message.MessageWriterRegistryPopulator;
import com.gerardnantel.grpc.service.RpcServiceFactory;
import com.gerardnantel.grpc.service.ServerServiceDefinitionFactory;
import com.gerardnantel.grpc.service.ServiceComponents;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures Spring beans for dynamic service binding.
 */
@Configuration
class ServiceConfiguration {
    private final ServiceComponents components = new ServiceComponents();

    @Bean
    ServerServiceDefinitionFactory serverServiceDefinitionFactory(MessageMarshallerFactory messageMarshallerFactory) {
        return components.serverServiceDefinitionFactory(messageMarshallerFactory);
    }

    @Bean
    RpcServiceFactory serviceFactory(
            MessageMetadataRegistry messageMetadataRegistry,
            FieldMetadataFactory fieldMetadataFactory,
            MessageParserRegistryPopulator messageParserRegistryPopulator,
            MessageWriterRegistryPopulator messageWriterRegistryPopulator,
            ServerServiceDefinitionFactory serverServiceDefinitionFactory
    ) {
        return components.serviceFactory(
                messageMetadataRegistry,
                fieldMetadataFactory,
                messageParserRegistryPopulator,
                messageWriterRegistryPopulator,
                serverServiceDefinitionFactory
        );
    }
}
