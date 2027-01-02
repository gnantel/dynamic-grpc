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
import com.google.protobuf.WireFormat;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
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
    private final Optional<ExplicitConstructor<?>> explicitConstructor;
    private final Map<Integer, Set<Integer>> wireTypesByFieldNumber = new HashMap<>();

    MessageParser(
            Class<MessageType> messageType,
            IIntegerKeyedCollection<IFieldParser> fieldParsers,
            IMessageFactory messageFactory,
            Supplier<IUnknownFieldParser> unknownFieldParserFactory,
            Optional<RecordConstructor<?>> recordConstructor,
            Optional<ExplicitConstructor<?>> explicitConstructor
    ) {
        this.messageType = messageType;
        this.fieldParsers = fieldParsers;
        this.messageFactory = messageFactory;
        this.unknownFieldParserFactory = unknownFieldParserFactory;
        this.recordConstructor = recordConstructor;
        this.explicitConstructor = explicitConstructor;
    }

    @Override
    public ProtoMessageLite<MessageType> parsePartialFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry)
            throws InvalidProtocolBufferException {
        MessageType result;
        if (recordConstructor.isPresent()) {
            result = parseRecord(recordConstructor.get(), input);
        } else if (explicitConstructor.isPresent()) {
            result = parseWithExplicitConstructor(explicitConstructor.get(), input);
        } else {
            result = parseOrdinaryMessage(input);
        }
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
        if (fieldParser == null || hasMismatchedWireType(parsingContext)) {
            parsingContext.readUnknownField();
            return;
        }
        fieldParser.parse(parsingContext);
    }

    private boolean hasMismatchedWireType(MessageParsingContext<?> parsingContext) {
        Set<Integer> wireTypes = wireTypesByFieldNumber.get(parsingContext.getFieldNumber());
        return wireTypes == null || excludesWireType(wireTypes, parsingContext.getWireType());
    }

    private static boolean excludesWireType(Set<Integer> wireTypes, int wireType) {
        return !wireTypes.contains(wireType);
    }

    private MessageType parseWithExplicitConstructor(ExplicitConstructor<?> constructor, CodedInputStream input)
            throws InvalidProtocolBufferException {
        Object[] arguments = constructor.newArguments();
        decodeInto(arguments, input);
        if (input.getBytesUntilLimit() > 0) {
            throw new InvalidProtocolBufferException("Truncated message " + messageType.getName());
        }
        return messageType.cast(constructor.construct(arguments));
    }

    private MessageType parseOrdinaryMessage(CodedInputStream input) throws InvalidProtocolBufferException {
        MessageType message = messageFactory.createDefaultInstance(messageType);
        decodeInto(message, input);
        return message;
    }

    void addFieldParser(FieldMetadata fieldMetadata, IFieldParser fieldParser) {
        addWireTypes(fieldMetadata);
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

    private void addWireTypes(FieldMetadata field) {
        Set<Integer> wireTypes = wireTypesByFieldNumber.computeIfAbsent(field.getFieldNumber(), ignored -> new HashSet<>());
        wireTypes.add(field.getProtoBufType().getWireType());
        if (field.acceptsPackedEncoding()) {
            wireTypes.add(WireFormat.WIRETYPE_LENGTH_DELIMITED);
        }
    }
}
