package com.gerardnantel.grpc.field.reader;

import com.google.protobuf.CodedInputStream;
import java.io.IOException;

class BytesFieldReader implements IFieldReader<byte[]> {
    @Override
    public byte[] read(CodedInputStream input) throws IOException {
        return input.readByteArray();
    }
}
