package com.gerardnantel.grpc.field.reader;

import java.io.IOException;

import com.google.protobuf.CodedInputStream;

class UInt32FieldReader implements IFieldReader<Integer> {
    @Override
    public Integer read(CodedInputStream input) throws IOException {
        return input.readUInt32();
    }
}