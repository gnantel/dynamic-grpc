package com.gerardnantel.grpc.field.parser;

import com.gerardnantel.grpc.field.setter.DecodedFieldAccessor;
import com.google.protobuf.CodedInputStream;
import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.WireFormat;
import java.io.IOException;

/**
 * Holds the mutable state for parsing one protobuf message.
 */
public final class MessageParsingContext<MessageType> {
    private final MessageType message;
    private final IUnknownFieldParser unknownFieldParser;
    private final ArrayFieldParsingContext arrayFieldParsingContext = new ArrayFieldParsingContext();
    private final OneOfParsingContext oneOfParsingContext = new OneOfParsingContext();
    private CodedInputStream input;
    private int tag;

    public MessageParsingContext(MessageType message, CodedInputStream input, IUnknownFieldParser unknownFieldParser) {
        this.message = message;
        this.input = input;
        this.unknownFieldParser = unknownFieldParser;
    }

    public boolean readNextField() throws IOException {
        tag = input.readTag();
        return tag != 0;
    }

    public int getFieldNumber() {
        return WireFormat.getTagFieldNumber(tag);
    }

    public int getWireType() {
        return WireFormat.getTagWireType(tag);
    }

    public void readUnknownField() throws IOException {
        readUnknownField(tag, unknownFieldParser);
    }

    private void readUnknownField(int unknownTag, IUnknownFieldParser parser) throws IOException {
        if (!parser.consume(input, unknownTag)) {
            throw new InvalidProtocolBufferException("Unexpected end-group tag in protobuf message");
        }
    }

    void skipUnknownField(int unknownTag) throws IOException {
        readUnknownField(unknownTag, IUnknownFieldParser.DISCARD);
    }

    MessageType message() {
        return message;
    }

    CodedInputStream input() {
        return input;
    }

    int tag() {
        return tag;
    }

    void appendArrayElement(DecodedFieldAccessor field, Class<?> componentType, Object value) {
        arrayFieldParsingContext.appendArrayElement(field, message, componentType, value);
    }

    void selectOneOfFieldParser(OneOfFieldParser<?> fieldParser) {
        oneOfParsingContext.selectOneOfFieldParser(message, fieldParser);
    }

    void parseWithInput(IFieldParser fieldParser, CodedInputStream nestedInput) throws IOException {
        CodedInputStream enclosingInput = input;
        input = nestedInput;
        try {
            fieldParser.parse(this);
        } finally {
            input = enclosingInput;
        }
    }

    public void finishMessage() {
        arrayFieldParsingContext.finish();
        unknownFieldParser.finish(message);
    }
}
