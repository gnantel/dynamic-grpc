package com.gerardnantel.grpc.field.writer;

import com.google.protobuf.CodedOutputStream;
import java.io.IOException;

/**
 * Writes Java byte arrays using protobuf bytes encoding.
 */
public class BytesFieldWriter implements IFieldWriter<byte[]> {
    private static final byte[] DEFAULT_VALUE = new byte[] {};

    @Override
    public byte[] getDefaultValue() {
        return DEFAULT_VALUE;
    }

    @Override
    public void write(byte[] value, CodedOutputStream output) throws IOException {
        output.writeByteArrayNoTag(value);
    }

    @Override
    public int getSerializedSize(byte[] value) {
        return CodedOutputStream.computeByteArraySizeNoTag(value);
    }
}
