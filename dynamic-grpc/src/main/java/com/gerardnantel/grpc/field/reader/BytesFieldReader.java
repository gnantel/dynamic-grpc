package com.gerardnantel.grpc.field.reader;

import java.io.IOException;

import com.google.protobuf.CodedInputStream;

class BytesFieldReader implements IFieldReader<byte[]> {
    @Override
    public byte[] read(CodedInputStream input) throws IOException {
        return input.readByteArray();
    }
}