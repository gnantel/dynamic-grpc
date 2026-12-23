package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.parser.IFieldParser;
import com.gerardnantel.grpc.field.parser.UnknownFieldParser;
import com.gerardnantel.grpc.field.setter.FieldSetterFactory;
import com.gerardnantel.grpc.utils.IIntegerKeyedCollection;
import com.gerardnantel.grpc.utils.IntegerKeyedCollectionFactory;
import java.util.function.Supplier;

/**
 * Creates parsers for mapped Java message types.
 */
public class MessageParserFactory {
    private final IMessageFactory messageFactory;

    public MessageParserFactory(MessageParserRegistry messageParserRegistry) {
        this(new AnyAwareMessageFactory(messageParserRegistry, new DefaultMessageFactory()));
    }

    MessageParserFactory(IMessageFactory messageFactory) {
        this.messageFactory = messageFactory;
    }

    @SuppressWarnings("unchecked")
    <MessageType> MessageParser<MessageType> create(MessageMetadata messageMetadata) {
        IIntegerKeyedCollection<IFieldParser> fieldParsers = IntegerKeyedCollectionFactory.create(
                messageMetadata.getFields(),
                FieldMetadata::getFieldNumber
        );
        return new MessageParser<>(
                (Class<MessageType>) messageMetadata.getRawType(),
                fieldParsers,
                messageFactory,
                unknownFieldParserFactory(messageMetadata)
        );
    }

    private static Supplier<UnknownFieldParser> unknownFieldParserFactory(MessageMetadata metadata) {
        if (metadata.unknownFieldTarget().isEmpty()) {
            return () -> UnknownFieldParser.DISCARD;
        }
        var setter = FieldSetterFactory.createUnknownFieldSetter(metadata.unknownFieldTarget().orElseThrow());
        return () -> UnknownFieldParser.preserving(setter);
    }
}
