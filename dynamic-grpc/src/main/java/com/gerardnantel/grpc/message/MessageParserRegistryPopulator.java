package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.parser.FieldParserFactory;
import com.gerardnantel.grpc.field.parser.IFieldParser;
import com.gerardnantel.grpc.field.parser.IUnknownFieldParser;
import java.lang.reflect.Type;
import java.util.function.Supplier;

/**
 * Creates and initializes parsers for newly discovered message types.
 */
public class MessageParserRegistryPopulator {
    private final MessageMetadataRegistry messageMetadataRegistry;
    private final MessageParserFactory messageParserFactory;
    private final MessageParserRegistry messageParserRegistry;
    private final FieldParserFactory fieldParserFactory;

    public MessageParserRegistryPopulator(
            MessageMetadataRegistry messageMetadataRegistry,
            MessageParserFactory messageParserFactory,
            MessageParserRegistry messageParserRegistry,
            FieldParserFactory fieldParserFactory
    ) {
        this.messageMetadataRegistry = messageMetadataRegistry;
        this.messageParserFactory = messageParserFactory;
        this.messageParserRegistry = messageParserRegistry;
        this.fieldParserFactory = fieldParserFactory;
    }

    public void addMessageTypes(Iterable<Type> messageTypes) {
        createMessageParsersForNewMessageTypes(messageTypes);
        createFieldParsersForNewMessageParsers(messageTypes);
    }

    private void createMessageParsersForNewMessageTypes(Iterable<Type> messageTypes) {
        for (Type messageType : messageTypes) {
            createAndRegisterMessageParser(messageType);
        }
    }

    private <MessageType> void createAndRegisterMessageParser(Type messageType) {
        MessageMetadata messageMetadata = messageMetadataRegistry.getForType(messageType);
        var unknownFieldParserFactory = messageMetadata.unknownFieldTarget()
                .<Supplier<IUnknownFieldParser>>map(target -> () -> fieldParserFactory.createUnknownFieldParser(target))
                .orElse(() -> IUnknownFieldParser.DISCARD);
        MessageParser<MessageType> messageParser = messageParserFactory.create(messageMetadata, unknownFieldParserFactory);
        messageParserRegistry.register(messageMetadata, messageParser);
    }

    private void createFieldParsersForNewMessageParsers(Iterable<Type> newMessageTypes) {
        for (Type messageType : newMessageTypes) {
            createFieldParsersForNewMessageParser(messageType);
        }
    }

    private <MessageType> void createFieldParsersForNewMessageParser(Type messageType) {
        MessageMetadata messageMetadata = messageMetadataRegistry.getForType(messageType);
        MessageParser<MessageType> messageParser = messageParserRegistry.getForType(messageType);
        for (FieldMetadata fieldMetadata : messageMetadata.getFields()) {
            messageParser.addFieldParser(fieldMetadata, createFieldParser(fieldMetadata));
        }
    }

    private IFieldParser createFieldParser(FieldMetadata field) {
        return fieldParserFactory.create(field);
    }
}
