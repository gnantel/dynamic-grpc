package com.gerardnantel.grpc.field.writer;

import java.io.IOException;

import com.google.protobuf.CodedOutputStream;

public class Fixed32FieldWriter implements IFieldWriter<Integer> {
    @Override
    public Integer getDefaultValue() {
        return 0;
    }

    @Override
    public void write(Integer value, CodedOutputStream output) throws IOException {
        output.writeFixed32NoTag(value);
    }

    @Override
    public int getSerializedSize(Integer value) {
        return CodedOutputStream.computeFixed32SizeNoTag(value);
    }
}
