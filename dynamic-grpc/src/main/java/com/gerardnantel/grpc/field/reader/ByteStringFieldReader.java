package com.gerardnantel.grpc.field.reader;

import com.google.protobuf.ByteString;
import com.google.protobuf.CodedInputStream;
import java.io.IOException;

/**
 * Reads protobuf bytes into {@link com.google.protobuf.ByteString} values.
 */
class ByteStringFieldReader implements IFieldReader<ByteString> {
    @Override
    public ByteString read(CodedInputStream input) throws IOException {
        return input.readBytes();
    }
}
