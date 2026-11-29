package com.gerardnantel.grpc.field.reader;

import com.google.protobuf.CodedInputStream;
import java.io.IOException;

/**
 * Reads protobuf fixed64 fields from coded input.
 */
class Fixed64FieldReader implements IFieldReader<Long> {
    @Override
    public Long read(CodedInputStream input) throws IOException {
        return input.readFixed64();
    }
}
