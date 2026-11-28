package com.gerardnantel.grpc.field.reader;

import java.io.IOException;

import com.google.protobuf.CodedInputStream;

class FloatFieldReader implements IFieldReader<Float> {
    @Override
    public Float read(CodedInputStream input) throws IOException {
        return input.readFloat();
    }
}