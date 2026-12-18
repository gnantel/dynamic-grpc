package com.gerardnantel.grpc.field.writer;

import com.google.protobuf.CodedOutputStream;
import java.io.IOException;

/**
 * Writes Java values using protobuf string encoding.
 */
class StringFieldWriter implements IFieldWriter<String> {
    @Override
    public void write(String value, CodedOutputStream output) throws IOException {
        output.writeStringNoTag(value);
    }

    @Override
    public int getSerializedSize(String value) {
        return CodedOutputStream.computeStringSizeNoTag(value);
    }
}
