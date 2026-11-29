package com.gerardnantel.grpc.field.reader;

import com.google.protobuf.CodedInputStream;
import java.io.IOException;

class Int64FieldReader implements IFieldReader<Long> {
    @Override
    public Long read(CodedInputStream input) throws IOException {
        return input.readInt64();
    }
}
