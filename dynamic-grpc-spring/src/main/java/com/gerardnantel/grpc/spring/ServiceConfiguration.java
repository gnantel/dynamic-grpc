package com.gerardnantel.grpc.spring;

import com.gerardnantel.grpc.field.FieldMetadataFactory;
import com.gerardnantel.grpc.field.writer.FieldWriterFactory;
import com.gerardnantel.grpc.message.MessageMarshallerFactory;
import com.gerardnantel.grpc.message.MessageMetadataRegistry;
import com.gerardnantel.grpc.message.MessageParserRegistryPopulator;
import com.gerardnantel.grpc.message.MessageWriterRegistryPopulator;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.gerardnantel.grpc.service.RpcServiceFactory;
import com.gerardnantel.grpc.service.ServerServiceDefinitionFactory;
import com.gerardnantel.grpc.service.ServiceSchemaValidator;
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
            FieldMetadataFactory fieldMetadataFactory,
            MessageParserRegistryPopulator messageParserRegistryPopulator,
            MessageWriterRegistryPopulator messageWriterRegistryPopulator,
            ServerServiceDefinitionFactory serverServiceDefinitionFactory,
            FieldWriterFactory fieldWriterFactory,
            ObjectProvider<ProtoSchema> schemaProvider
    ) {
        return new RpcServiceFactory(
                messageMetadataRegistry,
                fieldMetadataFactory,
                messageParserRegistryPopulator,
                messageWriterRegistryPopulator,
                serverServiceDefinitionFactory,
                ServiceSchemaValidator.createForOptionalSchema(schemaProvider.getIfAvailable(), fieldWriterFactory)
        );
    }

    @Bean
    ServerServiceDefinitionFactory serverServiceDefinitionFactory(MessageMarshallerFactory messageMarshallerFactory) {
        return new ServerServiceDefinitionFactory(messageMarshallerFactory);
    }
}
