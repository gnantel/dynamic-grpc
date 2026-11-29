package com.gerardnantel.grpc.field.reader;

import com.google.protobuf.CodedInputStream;
import java.io.IOException;

/**
 * Reads protobuf float fields from coded input.
 */
class FloatFieldReader implements IFieldReader<Float> {
    @Override
    public Float read(CodedInputStream input) throws IOException {
        return input.readFloat();
    }
}
