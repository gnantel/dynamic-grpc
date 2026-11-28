package com.gerardnantel.grpc.field.writer;

import java.io.IOException;

import com.google.protobuf.CodedOutputStream;

public class FloatFieldWriter implements IFieldWriter<Float> {
    @Override
    public Float getDefaultValue() {
        return 0.0f;
    }

    @Override
    public void write(Float value, CodedOutputStream output) throws IOException {
        output.writeFloatNoTag(value);
    }

    @Override
    public int getSerializedSize(Float value) {
        return CodedOutputStream.computeFloatSizeNoTag(value);
    }
}
