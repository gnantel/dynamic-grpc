package com.gerardnantel.grpc.field.parser;

import com.gerardnantel.grpc.field.setter.IFieldSetter;
import com.google.protobuf.CodedInputStream;
import java.io.IOException;

/**
 * Parses a field while enforcing protobuf oneof selection semantics.
 */
public class OneOfFieldParser<FieldType> implements IFieldParser {
    private final String oneOfName;
    private final IFieldParser delegateParser;
    private final IFieldSetter<FieldType> fieldSetter;

    OneOfFieldParser(String oneOfName, IFieldParser delegateParser, IFieldSetter<FieldType> fieldSetter) {
        this.oneOfName = oneOfName;
        this.delegateParser = delegateParser;
        this.fieldSetter = fieldSetter;
    }

    @Override
    public <MessageType> void parse(
            int tag,
            MessageType message,
            CodedInputStream input,
            RepeatedFieldParsingContext arrayParsingContext
    ) throws IOException {
        delegateParser.parse(tag, message, input, arrayParsingContext);
    }

    <MessageType> void clear(MessageType message) {
        fieldSetter.set(message, null);
    }

    String getOneOfName() {
        return oneOfName;
    }

    public IFieldParser getDelegateParser() {
        return delegateParser;
    }
}
