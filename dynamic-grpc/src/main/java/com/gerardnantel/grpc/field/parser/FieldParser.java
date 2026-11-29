package com.gerardnantel.grpc.field.parser;

import com.gerardnantel.grpc.field.reader.IFieldReader;
import com.gerardnantel.grpc.field.setter.IFieldSetter;
import com.google.protobuf.CodedInputStream;
import java.io.IOException;

/**
 * Reads a serialized field value from a {@link CodedInputStream} and updates a corresponding Java object instance field.
 *
 * Uses a {@link IFieldReader} to read the proto field values and a {@link IFieldSetter} to set the Java object field values. The separate
 * field reader and field setter concepts allow for the various necessary combinations of ways to read fields vs. ways to write them. For
 * example, a repeated message field will have a MessageFieldReader and a ListFieldSetter (or perhaps another collection field setter).
 *
 * @param <FieldType>
 *            the Java type of the field
 * @see IFieldReader
 * @see IFieldSetter
 */
public class FieldParser<FieldType> implements IFieldParser {
    private final IFieldReader<FieldType> fieldReader;
    private final IFieldSetter<FieldType> fieldSetter;

    FieldParser(IFieldReader<FieldType> fieldReader, IFieldSetter<FieldType> fieldSetter) {
        this.fieldReader = fieldReader;
        this.fieldSetter = fieldSetter;
    }

    @Override
    public <MessageType> void parse(int tag, MessageType message, CodedInputStream input) throws IOException {
        FieldType fieldValue = fieldReader.read(input);
        fieldSetter.set(message, fieldValue);
    }
}
