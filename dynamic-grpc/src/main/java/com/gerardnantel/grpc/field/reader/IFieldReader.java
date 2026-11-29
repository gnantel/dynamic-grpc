package com.gerardnantel.grpc.field.reader;

import com.google.protobuf.CodedInputStream;
import java.io.IOException;

public interface IFieldReader<T> {
    T read(CodedInputStream input) throws IOException;
}
