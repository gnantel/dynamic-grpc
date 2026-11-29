package com.gerardnantel.grpc.field.reader;

import com.google.protobuf.CodedInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;

class ByteBufferFieldReader implements IFieldReader<ByteBuffer> {
    @Override
    public ByteBuffer read(CodedInputStream input) throws IOException {
        return input.readByteBuffer();
    }
}
