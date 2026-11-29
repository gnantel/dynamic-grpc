package com.gerardnantel.grpc.field.writer;

import com.google.protobuf.CodedOutputStream;
import java.io.IOException;

/**
 * Writes Java values using protobuf sint64 encoding.
 */
public class SInt64FieldWriter implements IFieldWriter<Long> {
    @Override
    public Long getDefaultValue() {
        return 0L;
    }

    @Override
    public void write(Long value, CodedOutputStream output) throws IOException {
        output.writeSInt64NoTag(value);
    }

    @Override
    public int getSerializedSize(Long value) {
        return CodedOutputStream.computeSInt64SizeNoTag(value);
    }
}
