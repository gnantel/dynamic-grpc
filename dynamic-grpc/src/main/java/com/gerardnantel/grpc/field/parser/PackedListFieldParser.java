package com.gerardnantel.grpc.field.parser;

import java.io.IOException;

import com.google.protobuf.CodedInputStream;
import com.google.protobuf.WireFormat;

import com.gerardnantel.grpc.field.reader.IFieldReader;
import com.gerardnantel.grpc.field.setter.IFieldSetter;

public class PackedListFieldParser<FieldType> extends FieldParser<FieldType> {
    PackedListFieldParser(IFieldReader<FieldType> fieldReader, IFieldSetter<FieldType> fieldSetter) {
        super(fieldReader, fieldSetter);
    }

    @Override
    public <MessageType> void parse(int tag, MessageType message, CodedInputStream input) throws IOException {
        // TODO: For lists, a check will be done for a null list for each element and doesn't have to be.
        int wireType = tag % 8;
        if (wireType == WireFormat.WIRETYPE_LENGTH_DELIMITED) {
            int length = input.readRawVarint32();
            int oldLimit = input.pushLimit(length);
            while (input.getBytesUntilLimit() > 0) {
                super.parse(tag, message, input);
            }
            input.popLimit(oldLimit);
        } else {
            super.parse(tag, message, input);
        }
    }
}
