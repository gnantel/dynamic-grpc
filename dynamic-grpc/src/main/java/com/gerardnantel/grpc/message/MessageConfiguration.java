package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.parser.FieldParserFactory;
import com.gerardnantel.grpc.field.serializer.FieldSerializerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Provides Spring beans for message parsing, writing, metadata, and marshalling.
 */
@Configuration
public class MessageConfiguration {
    @Bean
    public MessageMarshallerFactory messageMarshallerFactory(
            MessageParserRegistry messageParserRegistry,
            MessageWriterRegistry messageWriterRegistry
    ) {
        return new MessageMarshallerFactory(messageParserRegistry, messageWriterRegistry);
    }

    @Bean
    public MessageParserFactory messageParserFactory() {
        return new MessageParserFactory(anyAwareMessageFactory());
    }

    @Bean
    public DefaultMessageFactory defaultMessageFactory() {
        return new DefaultMessageFactory();
    }

    @Bean
    public AnyAwareMessageFactory anyAwareMessageFactory() {
        return new AnyAwareMessageFactory(messageParserRegistry(), defaultMessageFactory());
    }

    @Bean
    public MessageParserRegistry messageParserRegistry() {
        return new MessageParserRegistry();
    }

    @Bean
    public MessageParserRegistryPopulator messageParserRegistryPopulator(
            MessageMetadataRegistry messageMetadataRegistry,
            MessageParserFactory messageParserFactory,
            MessageParserRegistry messageParserRegistry,
            FieldParserFactory fieldParserFactory
    ) {
        return new MessageParserRegistryPopulator(messageMetadataRegistry, messageParserFactory, messageParserRegistry, fieldParserFactory);
    }

    @Bean
    public MessageWriterFactory messageWriterFactory() {
        return new MessageWriterFactory();
    }

    @Bean
    public MessageWriterRegistry messageWriterRegistry() {
        return new MessageWriterRegistry();
    }

    @Bean
    public MessageWriterRegistryPopulator messageWriterRegistryPopulator(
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
    public MessageMetadataRegistry messageMetadataRegistry() {
        return new MessageMetadataRegistry();
    }
}
