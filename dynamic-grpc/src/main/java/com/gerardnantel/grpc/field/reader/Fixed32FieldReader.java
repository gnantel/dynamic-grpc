package com.gerardnantel.grpc.field.reader;

import com.google.protobuf.CodedInputStream;
import java.io.IOException;

/**
 * Reads protobuf fixed32 fields from coded input.
 */
class Fixed32FieldReader implements IFieldReader<Integer> {
    @Override
    public Integer read(CodedInputStream input) throws IOException {
        return input.readFixed32();
    }
}
