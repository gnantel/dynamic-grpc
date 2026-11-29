package com.gerardnantel.grpc.field.reader;

import com.google.protobuf.CodedInputStream;
import java.io.IOException;

/**
 * Defines how an untagged protobuf value is read from coded input.
 */
public interface IFieldReader<T> {
    T read(CodedInputStream input) throws IOException;
}
