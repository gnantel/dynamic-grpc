package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.parser.AnyFieldParser;
import com.gerardnantel.grpc.field.parser.IFieldParser;
import com.gerardnantel.grpc.field.parser.MessageParsingContext;
import com.gerardnantel.grpc.field.parser.OneOfFieldParser;
import com.gerardnantel.grpc.utils.IIntegerKeyedCollection;
import com.google.protobuf.AbstractParser;
import com.google.protobuf.CodedInputStream;
import com.google.protobuf.ExtensionRegistryLite;
import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.UnknownFieldSet;
import java.io.IOException;

/**
 * Parses protobuf input into mapped Java message instances.
 */
public class MessageParser<MessageType> extends AbstractParser<ProtoMessageLite<MessageType>> {
    private final Class<MessageType> messageType;
    private final IIntegerKeyedCollection<IFieldParser> fieldParsers;
    private final IMessageFactory messageFactory;
    private final UnknownFieldBinding unknownFieldBinding;

    MessageParser(
            Class<MessageType> messageType,
            IIntegerKeyedCollection<IFieldParser> fieldParsers,
            IMessageFactory messageFactory,
            UnknownFieldBinding unknownFieldBinding
    ) {
        this.messageType = messageType;
        this.fieldParsers = fieldParsers;
        this.messageFactory = messageFactory;
        this.unknownFieldBinding = unknownFieldBinding;
    }

    @Override
    public ProtoMessageLite<MessageType> parsePartialFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry)
            throws InvalidProtocolBufferException {
        MessageType message = newDefaultInstance();
        UnknownFieldSet.Builder unknownFields = unknownFieldBinding == null ? null : UnknownFieldSet.newBuilder();
        MessageParsingContext<MessageType> parsingContext = new MessageParsingContext<>(message, input, unknownFields);
        try {
            parseFields(parsingContext);
            parsingContext.finishArrayFields();
            if (unknownFieldBinding != null) {
                unknownFieldBinding.assign(message, unknownFields.build());
            }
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
