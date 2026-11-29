package com.gerardnantel.grpc.field.reader;

import com.google.protobuf.CodedInputStream;
import java.io.IOException;

class DoubleFieldReader implements IFieldReader<Double> {
    @Override
    public Double read(CodedInputStream input) throws IOException {
        return input.readDouble();
    }
}
