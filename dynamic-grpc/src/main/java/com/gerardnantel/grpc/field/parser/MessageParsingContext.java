package com.gerardnantel.grpc.field.parser;

import com.google.protobuf.CodedInputStream;
import java.io.IOException;
import java.lang.reflect.Field;

/**
 * Holds the mutable state for parsing one protobuf message.
 */
public final class MessageParsingContext<MessageType> {
    private final MessageType message;
    private final ArrayFieldParsingContext arrayFieldParsingContext = new ArrayFieldParsingContext();
    private final OneOfParsingContext oneOfParsingContext = new OneOfParsingContext();
    private CodedInputStream input;
    private int tag;

    public MessageParsingContext(MessageType message, CodedInputStream input) {
        this.message = message;
        this.input = input;
    }

    public boolean readNextField() throws IOException {
        tag = input.readTag();
        return tag != 0;
    }

    public int getFieldNumber() {
        return tag >> 3;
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

    void appendArrayElement(Field field, Class<?> componentType, Object value) {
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

    public void finishArrayFields() {
        arrayFieldParsingContext.finish();
    }
}
