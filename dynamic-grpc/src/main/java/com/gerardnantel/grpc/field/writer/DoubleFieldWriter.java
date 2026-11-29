package com.gerardnantel.grpc.field.writer;

import com.google.protobuf.CodedOutputStream;
import java.io.IOException;

/**
 * Writes Java values using protobuf double encoding.
 */
public class DoubleFieldWriter implements IFieldWriter<Double> {
    @Override
    public Double getDefaultValue() {
        return 0.0;
    }

    @Override
    public void write(Double value, CodedOutputStream output) throws IOException {
        output.writeDoubleNoTag(value);
    }

    @Override
    public int getSerializedSize(Double value) {
        return CodedOutputStream.computeDoubleSizeNoTag(value);
    }
}
