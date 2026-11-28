package com.gerardnantel.grpc.field.reader;

import java.io.IOException;

import com.google.protobuf.CodedInputStream;

class StringFieldReader implements IFieldReader<String> {
    @Override
    public String read(CodedInputStream input) throws IOException {
        return input.readStringRequireUtf8();
    }
}