package com.gerardnantel.grpc.spring;

import com.gerardnantel.grpc.field.FieldComponents;
import com.gerardnantel.grpc.field.FieldMetadataFactory;
import com.gerardnantel.grpc.field.parser.FieldParserFactory;
import com.gerardnantel.grpc.field.reader.FieldReaderFactory;
import com.gerardnantel.grpc.field.serializer.FieldSerializerFactory;
import com.gerardnantel.grpc.field.setter.FieldSetterFactory;
import com.gerardnantel.grpc.field.writer.FieldWriterFactory;
import com.gerardnantel.grpc.message.MessageMetadataRegistry;
import com.gerardnantel.grpc.message.MessageParserRegistry;
import com.gerardnantel.grpc.message.MessageWriterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures Spring beans for dynamic field mapping.
 */
@Configuration
class FieldConfiguration {
    private final FieldComponents components = new FieldComponents();

    @Bean
    FieldMetadataFactory fieldMetadataFactory() {
        return components.fieldMetadataFactory();
    }

    @Bean
    FieldSetterFactory fieldSetterFactory() {
        return components.fieldSetterFactory();
    }

    @Bean
    FieldReaderFactory fieldReaderFactory(MessageParserRegistry messageParserRegistry) {
        return components.fieldReaderFactory(messageParserRegistry);
    }

    @Bean
    FieldParserFactory fieldParserFactory(FieldReaderFactory fieldReaderFactory, FieldSetterFactory fieldSetterFactory) {
        return components.fieldParserFactory(fieldReaderFactory, fieldSetterFactory);
    }

    @Bean
    FieldWriterFactory fieldWriterFactory(MessageWriterRegistry messageWriterRegistry) {
        return components.fieldWriterFactory(messageWriterRegistry);
    }

    @Bean
    FieldSerializerFactory fieldSerializerFactory(
            MessageMetadataRegistry messageMetadataRegistry,
            FieldWriterFactory fieldWriterFactory
    ) {
        return components.fieldSerializerFactory(messageMetadataRegistry, fieldWriterFactory);
    }
}
