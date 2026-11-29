package com.gerardnantel.grpc.field.writer;

import com.google.protobuf.CodedOutputStream;
import java.io.IOException;

/**
 * Writes Java values using protobuf uint64 encoding.
 */
public class UInt64FieldWriter implements IFieldWriter<Long> {
    @Override
    public Long getDefaultValue() {
        return 0L;
    }

    @Override
    public void write(Long value, CodedOutputStream output) throws IOException {
        output.writeUInt64NoTag(value);
    }

    @Override
    public int getSerializedSize(Long value) {
        return CodedOutputStream.computeUInt64SizeNoTag(value);
    }
}
