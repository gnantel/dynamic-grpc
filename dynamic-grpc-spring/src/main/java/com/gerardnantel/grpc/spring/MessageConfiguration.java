package com.gerardnantel.grpc.spring;

import com.gerardnantel.grpc.field.parser.FieldParserFactory;
import com.gerardnantel.grpc.field.serializer.FieldSerializerFactory;
import com.gerardnantel.grpc.message.MessageComponents;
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
    private final MessageComponents components = new MessageComponents();

    @Bean
    MessageParserRegistry messageParserRegistry() {
        return components.messageParserRegistry();
    }

    @Bean
    MessageParserFactory messageParserFactory(MessageParserRegistry messageParserRegistry) {
        return components.messageParserFactory(messageParserRegistry);
    }

    @Bean
    MessageWriterFactory messageWriterFactory() {
        return components.messageWriterFactory();
    }

    @Bean
    MessageWriterRegistry messageWriterRegistry() {
        return components.messageWriterRegistry();
    }

    @Bean
    MessageMetadataRegistry messageMetadataRegistry() {
        return components.messageMetadataRegistry();
    }

    @Bean
    MessageMarshallerFactory messageMarshallerFactory(
            MessageParserRegistry messageParserRegistry,
            MessageWriterRegistry messageWriterRegistry
    ) {
        return components.messageMarshallerFactory(messageParserRegistry, messageWriterRegistry);
    }

    @Bean
    MessageParserRegistryPopulator messageParserRegistryPopulator(
            MessageMetadataRegistry messageMetadataRegistry,
            MessageParserFactory messageParserFactory,
            MessageParserRegistry messageParserRegistry,
            FieldParserFactory fieldParserFactory
    ) {
        return components.messageParserRegistryPopulator(
                messageMetadataRegistry,
                messageParserFactory,
                messageParserRegistry,
                fieldParserFactory
        );
    }

    @Bean
    MessageWriterRegistryPopulator messageWriterRegistryPopulator(
            MessageMetadataRegistry messageMetadataRegistry,
            MessageWriterFactory messageWriterFactory,
            MessageWriterRegistry messageWriterRegistry,
            FieldSerializerFactory fieldSerializerFactory
    ) {
        return components.messageWriterRegistryPopulator(
                messageMetadataRegistry,
                messageWriterFactory,
                messageWriterRegistry,
                fieldSerializerFactory
        );
    }
}
