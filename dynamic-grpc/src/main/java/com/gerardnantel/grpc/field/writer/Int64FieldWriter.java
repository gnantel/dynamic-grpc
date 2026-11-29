package com.gerardnantel.grpc.field.writer;

import com.google.protobuf.CodedOutputStream;
import java.io.IOException;

/**
 * Writes Java values using protobuf int64 encoding.
 */
public class Int64FieldWriter implements IFieldWriter<Long> {
    @Override
    public Long getDefaultValue() {
        return 0L;
    }

    @Override
    public void write(Long value, CodedOutputStream output) throws IOException {
        output.writeInt64NoTag(value);
    }

    @Override
    public int getSerializedSize(Long value) {
        return CodedOutputStream.computeInt64SizeNoTag(value);
    }
}
