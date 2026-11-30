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

/**
 * Creates components for protobuf field parsing and serialization.
 */
public class FieldConfiguration {
    public FieldParserFactory fieldParserFactory(FieldReaderFactory fieldReaderFactory, FieldSetterFactory fieldSetterFactory) {
        return new FieldParserFactory(fieldReaderFactory, fieldSetterFactory);
    }

    public FieldReaderFactory fieldReaderFactory(MessageParserRegistry messageParserRegistry) {
        // TODO: ExtensionRegistry handling
        return new FieldReaderFactory(messageParserRegistry, ExtensionRegistryLite.getEmptyRegistry());
    }

    public FieldSetterFactory fieldSetterFactory() {
        return new FieldSetterFactory();
    }

    public FieldSerializerFactory fieldSerializerFactory(
            MessageMetadataRegistry messageMetadataRegistry,
            FieldWriterFactory fieldWriterFactory
    ) {
        return new FieldSerializerFactory(messageMetadataRegistry, fieldWriterFactory);
    }

    public FieldWriterFactory fieldWriterFactory(MessageWriterRegistry messageWriterRegistry) {
        return new FieldWriterFactory(messageWriterRegistry);
    }

    public FieldMetadataFactory fieldMetadataFactory() {
        return new FieldMetadataFactory();
    }
}
