package com.gerardnantel.grpc.field.reader;

import com.google.protobuf.CodedInputStream;
import java.io.IOException;

class FloatFieldReader implements IFieldReader<Float> {
    @Override
    public Float read(CodedInputStream input) throws IOException {
        return input.readFloat();
    }
}
