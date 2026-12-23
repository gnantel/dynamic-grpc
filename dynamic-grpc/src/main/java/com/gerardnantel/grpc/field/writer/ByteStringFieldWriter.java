package com.gerardnantel.grpc.field.writer;

import com.google.protobuf.ByteString;
import com.google.protobuf.CodedOutputStream;
import java.io.IOException;

/** Writes immutable protobuf bytes without converting them to a Java byte array. */
final class ByteStringFieldWriter implements IFieldWriter<ByteString> {
    @Override
    public void write(ByteString value, CodedOutputStream output) throws IOException {
        output.writeBytesNoTag(value);
    }

    @Override
    public int getSerializedSize(ByteString value) {
        return CodedOutputStream.computeBytesSizeNoTag(value);
    }
}
