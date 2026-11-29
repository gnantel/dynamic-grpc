package com.gerardnantel.grpc.field.reader;

import com.google.protobuf.CodedInputStream;
import java.io.IOException;

/**
 * Reads protobuf double fields from coded input.
 */
class DoubleFieldReader implements IFieldReader<Double> {
    @Override
    public Double read(CodedInputStream input) throws IOException {
        return input.readDouble();
    }
}
