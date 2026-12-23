package com.gerardnantel.grpc.spring;

import com.gerardnantel.grpc.field.parser.FieldParserFactory;
import com.gerardnantel.grpc.field.serializer.FieldSerializerFactory;
import com.gerardnantel.grpc.field.setter.FieldSetterFactory;
import com.gerardnantel.grpc.message.MessageMarshallerFactory;
import com.gerardnantel.grpc.message.MessageMetadataRegistry;
import com.gerardnantel.grpc.message.MessageParserFactory;
import com.gerardnantel.grpc.message.MessageParserRegistry;
import com.gerardnantel.grpc.message.MessageParserRegistryPopulator;
import com.gerardnantel.grpc.message.MessageWriterFactory;
import com.gerardnantel.grpc.message.MessageWriterRegistry;
import com.gerardnantel.grpc.message.MessageWriterRegistryPopulator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures Spring beans for dynamic message mapping.
 */
@Configuration
class MessageConfiguration {
    @Bean
    MessageMarshallerFactory messageMarshallerFactory(
            MessageParserRegistry messageParserRegistry,
            MessageWriterRegistry messageWriterRegistry
    ) {
        return new MessageMarshallerFactory(messageParserRegistry, messageWriterRegistry);
    }

    @Bean
    MessageParserFactory messageParserFactory(MessageParserRegistry messageParserRegistry, FieldSetterFactory fieldSetterFactory) {
        return new MessageParserFactory(messageParserRegistry, fieldSetterFactory);
    }

    @Bean
    MessageParserRegistry messageParserRegistry() {
        return new MessageParserRegistry();
    }

    @Bean
    MessageParserRegistryPopulator messageParserRegistryPopulator(
            MessageMetadataRegistry messageMetadataRegistry,
            MessageParserFactory messageParserFactory,
            MessageParserRegistry messageParserRegistry,
            FieldParserFactory fieldParserFactory
    ) {
        return new MessageParserRegistryPopulator(
                messageMetadataRegistry,
                messageParserFactory,
                messageParserRegistry,
                fieldParserFactory
        );
    }

    @Bean
    MessageWriterFactory messageWriterFactory() {
        return new MessageWriterFactory();
    }

    @Bean
    MessageWriterRegistry messageWriterRegistry() {
        return new MessageWriterRegistry();
    }

    @Bean
    MessageWriterRegistryPopulator messageWriterRegistryPopulator(
            MessageMetadataRegistry messageMetadataRegistry,
            MessageWriterFactory messageWriterFactory,
            MessageWriterRegistry messageWriterRegistry,
            FieldSerializerFactory fieldSerializerFactory
    ) {
        return new MessageWriterRegistryPopulator(
                messageMetadataRegistry,
                messageWriterFactory,
                messageWriterRegistry,
                fieldSerializerFactory
        );
    }

    @Bean
    MessageMetadataRegistry messageMetadataRegistry() {
        return new MessageMetadataRegistry();
    }
}
