package com.gerardnantel.grpc.field.reader;

import com.google.protobuf.CodedInputStream;
import java.io.IOException;

class StringFieldReader implements IFieldReader<String> {
    @Override
    public String read(CodedInputStream input) throws IOException {
        return input.readStringRequireUtf8();
    }
}
