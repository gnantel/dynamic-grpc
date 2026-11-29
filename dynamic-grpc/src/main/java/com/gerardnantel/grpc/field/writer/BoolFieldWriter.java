package com.gerardnantel.grpc.field.writer;

import com.google.protobuf.CodedOutputStream;
import java.io.IOException;

/**
 * Writes Java values using protobuf boolean encoding.
 */
public class BoolFieldWriter implements IFieldWriter<Boolean> {
    @Override
    public Boolean getDefaultValue() {
        return false;
    }

    @Override
    public void write(Boolean value, CodedOutputStream output) throws IOException {
        output.writeBoolNoTag(value);
    }

    @Override
    public int getSerializedSize(Boolean value) {
        return CodedOutputStream.computeBoolSizeNoTag(value);
    }
}
