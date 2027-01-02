package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.parser.IFieldParser;
import com.gerardnantel.grpc.field.parser.IUnknownFieldParser;
import com.gerardnantel.grpc.field.setter.FieldSetterFactory;
import com.gerardnantel.grpc.field.setter.IFieldSetter;
import com.gerardnantel.grpc.utils.IIntegerKeyedCollection;
import com.gerardnantel.grpc.utils.IntegerKeyedCollectionFactory;
import com.google.protobuf.UnknownFieldSet;
import com.google.common.reflect.TypeToken;
import java.lang.reflect.Field;
import java.util.function.Supplier;

/**
 * Creates a reusable parser for each mapped message type. The unknown-field setter belongs to the type, but each parse needs its own
 * accumulator so nested and concurrent messages remain independent.
 */
public class MessageParserFactory {
    private final IMessageFactory messageFactory;
    private final FieldSetterFactory fieldSetterFactory;

    public MessageParserFactory(MessageParserRegistry messageParserRegistry, FieldSetterFactory fieldSetterFactory) {
        messageFactory = new AnyAwareMessageFactory(messageParserRegistry, new DefaultMessageFactory());
        this.fieldSetterFactory = fieldSetterFactory;
    }

    @SuppressWarnings("unchecked")
    <MessageType> MessageParser<MessageType> create(MessageMetadata messageMetadata) {
        IIntegerKeyedCollection<IFieldParser> fieldParsers = IntegerKeyedCollectionFactory.create(
                messageMetadata.getFields(),
                FieldMetadata::getFieldNumber
        );
        Supplier<IUnknownFieldParser> unknownFieldParserFactory = messageMetadata.unknownFieldTarget()
                .map(target -> createPreservingParserSupplier(messageMetadata, target))
                .orElse(() -> IUnknownFieldParser.DISCARD);
        return new MessageParser<>(
                (Class<MessageType>) messageMetadata.getRawType(),
                fieldParsers,
                messageFactory,
                unknownFieldParserFactory,
                messageMetadata.recordConstructor(),
                messageMetadata.explicitConstructor()
        );
    }

    private Supplier<IUnknownFieldParser> createPreservingParserSupplier(MessageMetadata messageMetadata, Field target) {
        IFieldSetter<UnknownFieldSet> setter = fieldSetterFactory.create(
                target,
                TypeToken.of(UnknownFieldSet.class),
                messageMetadata.decodedFieldAccessor(target)
        );
        return () -> IUnknownFieldParser.preserving(setter);
    }
}
