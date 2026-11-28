package com.gerardnantel.grpc.field.reader;

import java.io.IOException;

import com.google.protobuf.CodedInputStream;

class BoolFieldReader implements IFieldReader<Boolean> {
    @Override
    public Boolean read(CodedInputStream input) throws IOException {
        return input.readBool();
    }
}
