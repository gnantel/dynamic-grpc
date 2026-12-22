package com.gerardnantel.grpc.field.parser;

import com.gerardnantel.grpc.field.reader.IFieldReader;
import com.gerardnantel.grpc.field.setter.IFieldSetter;
import com.google.protobuf.CodedInputStream;
import java.io.IOException;

/**
 * Reads a serialized field value from a {@link CodedInputStream} and updates a corresponding Java object instance field.
 *
 * Uses an {@link IFieldReader} to read the protobuf field value and an {@link IFieldSetter} to set the Java object field value. The
 * separate reader and setter concepts allow the necessary combinations; for example, a repeated message field pairs a message reader with a
 * list setter.
 *
 * @param <FieldType>
 *            the Java type of the field
 * @see IFieldReader
 * @see IFieldSetter
 */
class FieldParser<FieldType> implements IFieldParser {
    private final IFieldReader<FieldType> fieldReader;
    private final IFieldSetter<FieldType> fieldSetter;

    FieldParser(IFieldReader<FieldType> fieldReader, IFieldSetter<FieldType> fieldSetter) {
        this.fieldReader = fieldReader;
        this.fieldSetter = fieldSetter;
    }

    @Override
    public <MessageType> void fieldEncountered(MessageParsingContext<MessageType> parsingContext) {
        fieldSetter.fieldEncountered(parsingContext.message());
    }

    @Override
    public <MessageType> void parse(MessageParsingContext<MessageType> parsingContext) throws IOException {
        FieldType fieldValue = fieldReader.read(parsingContext.input());
        fieldSetter.set(parsingContext.message(), fieldValue);
    }
}
