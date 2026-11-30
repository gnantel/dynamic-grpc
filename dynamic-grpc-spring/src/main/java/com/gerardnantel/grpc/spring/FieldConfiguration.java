package com.gerardnantel.grpc.spring;

import com.gerardnantel.grpc.field.FieldMetadataFactory;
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
 * Configures Spring beans for dynamic field mapping.
 */
@Configuration
class FieldConfiguration {
    @Bean
    FieldMetadataFactory fieldMetadataFactory() {
        return new FieldMetadataFactory();
    }

    @Bean
    FieldSetterFactory fieldSetterFactory() {
        return new FieldSetterFactory();
    }

    @Bean
    FieldReaderFactory fieldReaderFactory(MessageParserRegistry messageParserRegistry) {
        return new FieldReaderFactory(messageParserRegistry, ExtensionRegistryLite.getEmptyRegistry());
    }

    @Bean
    FieldParserFactory fieldParserFactory(FieldReaderFactory fieldReaderFactory, FieldSetterFactory fieldSetterFactory) {
        return new FieldParserFactory(fieldReaderFactory, fieldSetterFactory);
    }

    @Bean
    FieldWriterFactory fieldWriterFactory(MessageWriterRegistry messageWriterRegistry) {
        return new FieldWriterFactory(messageWriterRegistry);
    }

    @Bean
    FieldSerializerFactory fieldSerializerFactory(
            MessageMetadataRegistry messageMetadataRegistry,
            FieldWriterFactory fieldWriterFactory
    ) {
        return new FieldSerializerFactory(messageMetadataRegistry, fieldWriterFactory);
    }
}
