package com.gerardnantel.grpc.field.writer;

import com.google.protobuf.CodedOutputStream;
import java.io.IOException;

/**
 * Writes Java byte arrays using protobuf bytes encoding.
 */
class BytesFieldWriter implements IFieldWriter<byte[]> {
    @Override
    public void write(byte[] value, CodedOutputStream output) throws IOException {
        output.writeByteArrayNoTag(value);
    }

    @Override
    public int getSerializedSize(byte[] value) {
        return CodedOutputStream.computeByteArraySizeNoTag(value);
    }
}
