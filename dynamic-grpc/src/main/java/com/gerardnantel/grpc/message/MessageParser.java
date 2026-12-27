package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.parser.AnyFieldParser;
import com.gerardnantel.grpc.field.parser.IFieldParser;
import com.gerardnantel.grpc.field.parser.MessageParsingContext;
import com.gerardnantel.grpc.field.parser.OneOfFieldParser;
import com.gerardnantel.grpc.field.parser.IUnknownFieldParser;
import com.gerardnantel.grpc.utils.IIntegerKeyedCollection;
import com.google.protobuf.AbstractParser;
import com.google.protobuf.CodedInputStream;
import com.google.protobuf.ExtensionRegistryLite;
import com.google.protobuf.InvalidProtocolBufferException;
import java.io.IOException;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Parses protobuf input into mapped Java message instances.
 */
public class MessageParser<MessageType> extends AbstractParser<ProtoMessageLite<MessageType>> {
    private final Class<MessageType> messageType;
    private final IIntegerKeyedCollection<IFieldParser> fieldParsers;
    private final IMessageFactory messageFactory;
    private final Supplier<IUnknownFieldParser> unknownFieldParserFactory;
    private final Optional<RecordConstructor<?>> recordConstructor;

    MessageParser(
            Class<MessageType> messageType,
            IIntegerKeyedCollection<IFieldParser> fieldParsers,
            IMessageFactory messageFactory,
            Supplier<IUnknownFieldParser> unknownFieldParserFactory,
            Optional<RecordConstructor<?>> recordConstructor
    ) {
        this.messageType = messageType;
        this.fieldParsers = fieldParsers;
        this.messageFactory = messageFactory;
        this.unknownFieldParserFactory = unknownFieldParserFactory;
        this.recordConstructor = recordConstructor;
    }

    @Override
    public ProtoMessageLite<MessageType> parsePartialFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry)
            throws InvalidProtocolBufferException {
        MessageType result = recordConstructor.isPresent() ? parseRecord(recordConstructor.get(), input) : parseOrdinaryMessage(input);
        return new ProtoMessageLite<>(result);
    }

    private MessageType parseRecord(RecordConstructor<?> constructor, CodedInputStream input) throws InvalidProtocolBufferException {
        Object[] arguments = constructor.newArguments();
        decodeInto(arguments, input);
        if (input.getBytesUntilLimit() > 0) {
            throw new InvalidProtocolBufferException("Truncated record message " + messageType.getName());
        }
        return messageType.cast(constructor.construct(arguments));
    }

    private void decodeInto(Object target, CodedInputStream input) throws InvalidProtocolBufferException {
        var parsingContext = new MessageParsingContext<>(target, input, unknownFieldParserFactory.get());
        try {
            parseFields(parsingContext);
            parsingContext.finishMessage();
        } catch (IOException e) {
            throw new InvalidProtocolBufferException(e);
        }
    }

    private void parseFields(MessageParsingContext<?> parsingContext) throws IOException {
        while (parsingContext.readNextField()) {
            parseField(parsingContext);
        }
    }

    private void parseField(MessageParsingContext<?> parsingContext) throws IOException {
        IFieldParser fieldParser = fieldParsers.get(parsingContext.getFieldNumber());
        if (fieldParser == null) {
            parsingContext.readUnknownField();
            return;
        }
        fieldParser.parse(parsingContext);
    }

    private MessageType parseOrdinaryMessage(CodedInputStream input) throws InvalidProtocolBufferException {
        MessageType message = messageFactory.createDefaultInstance(messageType);
        decodeInto(message, input);
        return message;
    }

    void addFieldParser(FieldMetadata fieldMetadata, IFieldParser fieldParser) {
        IFieldParser existingFieldParser = fieldParsers.get(fieldMetadata.getFieldNumber());
        if (existingFieldParser != null) {
            // TODO: Refactor the code so this complex logic is not necessary
            if (existingFieldParser instanceof OneOfFieldParser) {
                existingFieldParser = ((OneOfFieldParser) existingFieldParser).getDelegateParser();
            }
            if (!(existingFieldParser instanceof AnyFieldParser)) {
                throw new IllegalStateException(
                        "More than one Java field is annotated with the same field number and not annotated with @Any"
                );
            }
            ((AnyFieldParser) existingFieldParser).addFieldParser(fieldMetadata.getTypeUrl(), fieldParser);
        } else {
            fieldParsers.add(fieldMetadata.getFieldNumber(), fieldParser);
        }
    }
}
