package com.gerardnantel.grpc.field.reader;

import com.google.protobuf.CodedInputStream;
import java.io.IOException;

/**
 * Reads protobuf boolean fields from coded input.
 */
class BoolFieldReader implements IFieldReader<Boolean> {
    @Override
    public Boolean read(CodedInputStream input) throws IOException {
        return input.readBool();
    }
}
