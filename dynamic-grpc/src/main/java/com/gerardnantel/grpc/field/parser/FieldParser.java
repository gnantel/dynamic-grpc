package com.gerardnantel.grpc.field.parser;

import com.gerardnantel.grpc.field.reader.IFieldReader;
import com.gerardnantel.grpc.field.setter.IFieldSetter;
import com.google.protobuf.CodedInputStream;
import java.io.IOException;

/** Parses one protobuf value by pairing its wire reader with Java field assignment. */
class FieldParser<FieldType> implements IFieldParser {
    private final IFieldReader<FieldType> fieldReader;
    private final IFieldSetter<FieldType> fieldSetter;

    FieldParser(IFieldReader<FieldType> fieldReader, IFieldSetter<FieldType> fieldSetter) {
        this.fieldReader = fieldReader;
        this.fieldSetter = fieldSetter;
    }

    @Override
    public <MessageType> void parse(
            int tag,
            MessageType message,
            CodedInputStream input,
            RepeatedFieldParsingContext arrayParsingContext
    ) throws IOException {
        FieldType fieldValue = fieldReader.read(input);
        fieldSetter.set(message, fieldValue);
    }
}
