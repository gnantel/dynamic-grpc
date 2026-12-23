package com.gerardnantel.grpc.field.reader;

import com.google.protobuf.CodedInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;

/**
 * Gives each decoded buffer its own bytes and a read-only view, independent of the input's lifetime and aliasing settings.
 */
class ByteBufferFieldReader implements IFieldReader<ByteBuffer> {
    @Override
    public ByteBuffer read(CodedInputStream input) throws IOException {
        return ByteBuffer.wrap(input.readByteArray()).asReadOnlyBuffer();
    }
}
