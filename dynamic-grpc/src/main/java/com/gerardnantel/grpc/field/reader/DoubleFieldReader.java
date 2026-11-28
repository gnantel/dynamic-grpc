package com.gerardnantel.grpc.field.reader;

import java.io.IOException;

import com.google.protobuf.CodedInputStream;

class DoubleFieldReader implements IFieldReader<Double> {
    @Override
    public Double read(CodedInputStream input) throws IOException {
        return input.readDouble();
    }
}