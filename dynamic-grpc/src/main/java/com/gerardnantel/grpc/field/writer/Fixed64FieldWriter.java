package com.gerardnantel.grpc.field.writer;

import com.google.protobuf.CodedOutputStream;
import java.io.IOException;

/**
 * Writes Java values using protobuf fixed64 encoding.
 */
public class Fixed64FieldWriter implements IFieldWriter<Long> {
    @Override
    public Long getDefaultValue() {
        return 0L;
    }

    @Override
    public void write(Long value, CodedOutputStream output) throws IOException {
        output.writeFixed64NoTag(value);
    }

    @Override
    public int getSerializedSize(Long value) {
        return CodedOutputStream.computeFixed64SizeNoTag(value);
    }
}
