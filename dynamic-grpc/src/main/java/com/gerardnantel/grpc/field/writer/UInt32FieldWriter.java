package com.gerardnantel.grpc.field.writer;

import com.google.protobuf.CodedOutputStream;
import java.io.IOException;

/**
 * Writes Java values using protobuf uint32 encoding.
 */
public class UInt32FieldWriter implements IFieldWriter<Integer> {
    @Override
    public Integer getDefaultValue() {
        return 0;
    }

    @Override
    public void write(Integer value, CodedOutputStream output) throws IOException {
        output.writeUInt32NoTag(value);
    }

    @Override
    public int getSerializedSize(Integer value) {
        return CodedOutputStream.computeUInt32SizeNoTag(value);
    }
}
