package com.gerardnantel.grpc.field.writer;

import java.io.IOException;

import com.google.protobuf.CodedOutputStream;

public interface IFieldWriter<FieldType> {
    FieldType getDefaultValue();

    void write(FieldType value, CodedOutputStream output) throws IOException;

    int getSerializedSize(FieldType value);
}
