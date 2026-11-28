package com.gerardnantel.grpc.field.reader;

import java.io.IOException;

import com.google.protobuf.ByteString;
import com.google.protobuf.CodedInputStream;

class ByteStringFieldReader implements IFieldReader<ByteString> {
    @Override
    public ByteString read(CodedInputStream input) throws IOException {
        return input.readBytes();
    }
}