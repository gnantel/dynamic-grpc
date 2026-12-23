package com.gerardnantel.grpc.field.writer;

import com.google.protobuf.CodedOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;

/**
 * Encodes only the remaining bytes without consuming the caller's buffer. Protobuf's ByteBuffer size and raw-write methods use capacity, so
 * both operations use a slice of the selected range.
 */
final class ByteBufferFieldWriter implements IFieldWriter<ByteBuffer> {
    @Override
    public void write(ByteBuffer value, CodedOutputStream output) throws IOException {
        ByteBuffer remaining = value.slice();
        output.writeUInt32NoTag(remaining.remaining());
        output.writeRawBytes(remaining);
    }

    @Override
    public int getSerializedSize(ByteBuffer value) {
        return CodedOutputStream.computeByteBufferSizeNoTag(value.slice());
    }
}
