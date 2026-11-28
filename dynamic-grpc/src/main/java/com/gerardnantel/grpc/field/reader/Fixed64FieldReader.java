package com.gerardnantel.grpc.field.reader;

import java.io.IOException;

import com.google.protobuf.CodedInputStream;

class Fixed64FieldReader implements IFieldReader<Long> {
    @Override
    public Long read(CodedInputStream input) throws IOException {
        return input.readFixed64();
    }
}