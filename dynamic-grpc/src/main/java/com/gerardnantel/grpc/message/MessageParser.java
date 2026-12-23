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
import java.util.function.Supplier;

/**
 * Parses protobuf input into mapped Java message instances.
 */
public class MessageParser<MessageType> extends AbstractParser<ProtoMessageLite<MessageType>> {
    private final Class<MessageType> messageType;
    private final IIntegerKeyedCollection<IFieldParser> fieldParsers;
    private final IMessageFactory messageFactory;
    private final Supplier<IUnknownFieldParser> unknownFieldParserFactory;

    MessageParser(
            Class<MessageType> messageType,
            IIntegerKeyedCollection<IFieldParser> fieldParsers,
            IMessageFactory messageFactory,
            Supplier<IUnknownFieldParser> unknownFieldParserFactory
    ) {
        this.messageType = messageType;
        this.fieldParsers = fieldParsers;
        this.messageFactory = messageFactory;
        this.unknownFieldParserFactory = unknownFieldParserFactory;
    }

    @Override
    public ProtoMessageLite<MessageType> parsePartialFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry)
            throws InvalidProtocolBufferException {
        MessageType message = newDefaultInstance();
        MessageParsingContext<MessageType> parsingContext = new MessageParsingContext<>(message, input, unknownFieldParserFactory.get());
        try {
            parseFields(parsingContext);
            parsingContext.finishMessage();
        } catch (IOException e) {
            throw new InvalidProtocolBufferException(e);
        }

        return new ProtoMessageLite<>(message);
    }

    private MessageType newDefaultInstance() {
        return messageFactory.createDefaultInstance(messageType);
    }

    private void parseFields(MessageParsingContext<MessageType> parsingContext) throws IOException {
        while (parsingContext.readNextField()) {
            parseField(parsingContext);
        }
    }

    private void parseField(MessageParsingContext<MessageType> parsingContext) throws IOException {
        IFieldParser fieldParser = fieldParsers.get(parsingContext.getFieldNumber());
        if (fieldParser == null) {
            parsingContext.readUnknownField();
            return;
        }
        fieldParser.parse(parsingContext);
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
