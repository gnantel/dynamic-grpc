package com.gerardnantel.grpc.field;

import com.gerardnantel.grpc.field.parser.FieldParserFactory;
import com.gerardnantel.grpc.field.reader.FieldReaderFactory;
import com.gerardnantel.grpc.field.serializer.FieldSerializerFactory;
import com.gerardnantel.grpc.field.setter.FieldSetterFactory;
import com.gerardnantel.grpc.field.writer.FieldWriterFactory;
import com.gerardnantel.grpc.message.MessageMetadataRegistry;
import com.gerardnantel.grpc.message.MessageParserRegistry;
import com.gerardnantel.grpc.message.MessageWriterRegistry;
import com.google.protobuf.ExtensionRegistryLite;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Provides Spring beans for protobuf field parsing and serialization.
 */
@Configuration
public class FieldConfiguration {
    @Bean
    public FieldParserFactory fieldParserFactory(FieldReaderFactory fieldReaderFactory, FieldSetterFactory fieldSetterFactory) {
        return new FieldParserFactory(fieldReaderFactory, fieldSetterFactory);
    }

    @Bean
    public FieldReaderFactory fieldReaderFactory(MessageParserRegistry messageParserRegistry) {
        // TODO: ExtensionRegistry handling
        return new FieldReaderFactory(messageParserRegistry, ExtensionRegistryLite.getEmptyRegistry());
    }

    @Bean
    public FieldSetterFactory fieldSetterFactory() {
        return new FieldSetterFactory();
    }

    @Bean
    public FieldSerializerFactory fieldSerializerFactory(
            MessageMetadataRegistry messageMetadataRegistry,
            FieldWriterFactory fieldWriterFactory
    ) {
        return new FieldSerializerFactory(messageMetadataRegistry, fieldWriterFactory);
    }

    @Bean
    public FieldWriterFactory fieldWriterFactory(MessageWriterRegistry messageWriterRegistry) {
        return new FieldWriterFactory(messageWriterRegistry);
    }

    @Bean
    public FieldMetadataFactory fieldMetadataFactory() {
        return new FieldMetadataFactory();
    }
}
