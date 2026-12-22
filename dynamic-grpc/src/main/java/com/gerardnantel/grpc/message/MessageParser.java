package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.parser.AnyFieldParser;
import com.gerardnantel.grpc.field.parser.IFieldParser;
import com.gerardnantel.grpc.field.parser.OneOfFieldParser;
import com.gerardnantel.grpc.field.parser.OneOfParsingContext;
import com.gerardnantel.grpc.field.parser.RepeatedFieldParsingContext;
import com.gerardnantel.grpc.utils.IIntegerKeyedCollection;
import com.google.protobuf.AbstractParser;
import com.google.protobuf.CodedInputStream;
import com.google.protobuf.ExtensionRegistryLite;
import com.google.protobuf.InvalidProtocolBufferException;
import java.io.IOException;

/**
 * Parses protobuf input into mapped Java message instances.
 */
public class MessageParser<MessageType> extends AbstractParser<ProtoMessageLite<MessageType>> {
    private final Class<MessageType> messageType;
    private final IIntegerKeyedCollection<IFieldParser> fieldParsers;
    private final IMessageFactory messageFactory;

    MessageParser(Class<MessageType> messageType, IIntegerKeyedCollection<IFieldParser> fieldParsers, IMessageFactory messageFactory) {
        this.messageType = messageType;
        this.fieldParsers = fieldParsers;
        this.messageFactory = messageFactory;
    }

    @Override
    public ProtoMessageLite<MessageType> parsePartialFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry)
            throws InvalidProtocolBufferException {
        MessageType message = newDefaultInstance();
        RepeatedFieldParsingContext arrayParsingContext = new RepeatedFieldParsingContext();
        try {
            parseFields(message, input, arrayParsingContext);
            arrayParsingContext.assignArrays();
        } catch (IOException e) {
            throw new InvalidProtocolBufferException(e);
        }

        return new ProtoMessageLite<>(message);
    }

    private MessageType newDefaultInstance() {
        return messageFactory.createDefaultInstance(messageType);
    }

    private void parseFields(
            MessageType message,
            CodedInputStream input,
            RepeatedFieldParsingContext arrayParsingContext
    ) throws IOException {
        OneOfParsingContext oneOfContext = null;
        while (true) {
            int tag = input.readTag();
            if (tag == 0) {
                return;
            }
            oneOfContext = parseField(message, tag, input, oneOfContext, arrayParsingContext);
        }
    }

    private OneOfParsingContext parseField(
            MessageType message,
            int tag,
            CodedInputStream input,
            OneOfParsingContext context,
            RepeatedFieldParsingContext arrayParsingContext
    )
            throws IOException {
        IFieldParser fieldParser = fieldParsers.get(tag >> 3);

        if (fieldParser instanceof OneOfFieldParser) {
            context = getOrCreateParsingContext(context);
            context.reportOneOfFieldParser(message, (OneOfFieldParser<?>) fieldParser);
        }

        fieldParser.parse(tag, message, input, arrayParsingContext);

        return context;
    }

    private OneOfParsingContext getOrCreateParsingContext(OneOfParsingContext context) {
        if (context != null) {
            return context;
        }
        return new OneOfParsingContext();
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
