package com.gerardnantel.grpc.field.reader;

import com.google.protobuf.ByteString;
import com.google.protobuf.CodedInputStream;
import java.io.IOException;

class ByteStringFieldReader implements IFieldReader<ByteString> {
    @Override
    public ByteString read(CodedInputStream input) throws IOException {
        return input.readBytes();
    }
}
