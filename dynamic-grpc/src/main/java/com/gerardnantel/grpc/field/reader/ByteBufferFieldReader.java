package com.gerardnantel.grpc.field.reader;

import java.io.IOException;
import java.nio.ByteBuffer;

import com.google.protobuf.CodedInputStream;

class ByteBufferFieldReader implements IFieldReader<ByteBuffer> {
    @Override
    public ByteBuffer read(CodedInputStream input) throws IOException {
        return input.readByteBuffer();
    }
}