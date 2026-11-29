package com.gerardnantel.grpc.field.reader;

import com.google.protobuf.CodedInputStream;
import java.io.IOException;

class UInt32FieldReader implements IFieldReader<Integer> {
    @Override
    public Integer read(CodedInputStream input) throws IOException {
        return input.readUInt32();
    }
}
