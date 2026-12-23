package com.gerardnantel.grpc.spring;

import com.gerardnantel.grpc.field.FieldMetadataFactory;
import com.gerardnantel.grpc.message.MessageMarshallerFactory;
import com.gerardnantel.grpc.message.MessageMetadataRegistry;
import com.gerardnantel.grpc.message.MessageParserRegistryPopulator;
import com.gerardnantel.grpc.message.MessageWriterRegistryPopulator;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.gerardnantel.grpc.service.RpcContractFactory;
import com.gerardnantel.grpc.service.RpcServiceFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures Spring beans for dynamic service binding.
 */
@Configuration
class ServiceConfiguration {
    @Bean
    RpcContractFactory contractFactory(
            MessageMetadataRegistry messageMetadataRegistry,
            MessageParserRegistryPopulator messageParserRegistryPopulator,
            MessageWriterRegistryPopulator messageWriterRegistryPopulator,
            MessageMarshallerFactory messageMarshallerFactory,
            FieldMetadataFactory fieldMetadataFactory,
            ObjectProvider<ProtoSchema> schemaProvider
    ) {
        return new RpcContractFactory(
                messageMetadataRegistry,
                messageParserRegistryPopulator,
                messageWriterRegistryPopulator,
                messageMarshallerFactory,
                fieldMetadataFactory,
                schemaProvider.getIfAvailable()
        );
    }

    @Bean
    RpcServiceFactory serviceFactory(RpcContractFactory contractFactory) {
        return new RpcServiceFactory(contractFactory);
    }
}
