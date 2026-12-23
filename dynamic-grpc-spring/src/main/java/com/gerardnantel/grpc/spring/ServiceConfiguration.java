package com.gerardnantel.grpc.spring;

import com.gerardnantel.grpc.field.FieldMetadataFactory;
import com.gerardnantel.grpc.message.MessageMarshallerFactory;
import com.gerardnantel.grpc.message.MessageMetadataRegistry;
import com.gerardnantel.grpc.message.MessageParserRegistryPopulator;
import com.gerardnantel.grpc.message.MessageWriterRegistryPopulator;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.gerardnantel.grpc.service.RpcServiceFactory;
import com.gerardnantel.grpc.service.ServerServiceDefinitionFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures Spring beans for dynamic service binding.
 */
@Configuration
class ServiceConfiguration {
    @Bean
    RpcServiceFactory serviceFactory(
            MessageMetadataRegistry messageMetadataRegistry,
            MessageParserRegistryPopulator messageParserRegistryPopulator,
            MessageWriterRegistryPopulator messageWriterRegistryPopulator,
            ServerServiceDefinitionFactory serverServiceDefinitionFactory,
            ObjectProvider<ProtoSchema> schemaProvider,
            FieldMetadataFactory fieldMetadataFactory
    ) {
        return new RpcServiceFactory(
                messageMetadataRegistry,
                messageParserRegistryPopulator,
                messageWriterRegistryPopulator,
                serverServiceDefinitionFactory,
                schemaProvider.getIfAvailable(),
                fieldMetadataFactory
        );
    }

    @Bean
    ServerServiceDefinitionFactory serverServiceDefinitionFactory(MessageMarshallerFactory messageMarshallerFactory) {
        return new ServerServiceDefinitionFactory(messageMarshallerFactory);
    }
}
