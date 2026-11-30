package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.parser.FieldParserFactory;
import com.gerardnantel.grpc.field.serializer.FieldSerializerFactory;

/**
 * Creates components for message parsing, writing, metadata, and marshalling.
 */
public class MessageConfiguration {
    public MessageParserRegistry messageParserRegistry() {
        return new MessageParserRegistry();
    }

    public MessageParserFactory messageParserFactory(MessageParserRegistry messageParserRegistry) {
        return new MessageParserFactory(anyAwareMessageFactory(messageParserRegistry));
    }

    private AnyAwareMessageFactory anyAwareMessageFactory(MessageParserRegistry messageParserRegistry) {
        return new AnyAwareMessageFactory(messageParserRegistry, defaultMessageFactory());
    }

    private DefaultMessageFactory defaultMessageFactory() {
        return new DefaultMessageFactory();
    }

    public MessageWriterFactory messageWriterFactory() {
        return new MessageWriterFactory();
    }

    public MessageWriterRegistry messageWriterRegistry() {
        return new MessageWriterRegistry();
    }

    public MessageMetadataRegistry messageMetadataRegistry() {
        return new MessageMetadataRegistry();
    }

    public MessageMarshallerFactory messageMarshallerFactory(
            MessageParserRegistry messageParserRegistry,
            MessageWriterRegistry messageWriterRegistry
    ) {
        return new MessageMarshallerFactory(messageParserRegistry, messageWriterRegistry);
    }

    public MessageParserRegistryPopulator messageParserRegistryPopulator(
            MessageMetadataRegistry messageMetadataRegistry,
            MessageParserFactory messageParserFactory,
            MessageParserRegistry messageParserRegistry,
            FieldParserFactory fieldParserFactory
    ) {
        return new MessageParserRegistryPopulator(messageMetadataRegistry, messageParserFactory, messageParserRegistry, fieldParserFactory);
    }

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
}
