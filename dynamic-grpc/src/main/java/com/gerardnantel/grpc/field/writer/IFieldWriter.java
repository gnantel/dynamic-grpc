package com.gerardnantel.grpc.field.writer;

import com.google.protobuf.CodedOutputStream;
import java.io.IOException;

/**
 * Defines how an untagged Java value is written to protobuf output.
 */
public interface IFieldWriter<FieldType> {
    FieldType getDefaultValue();

    void write(FieldType value, CodedOutputStream output) throws IOException;

    int getSerializedSize(FieldType value);
}
