package com.gerardnantel.grpc.field.reader;

import java.io.IOException;

import com.google.protobuf.CodedInputStream;

class SInt32FieldReader implements IFieldReader<Integer> {
    @Override
    public Integer read(CodedInputStream input) throws IOException {
        return input.readSInt32();
    }
}