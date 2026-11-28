package com.gerardnantel.grpc.field.reader;

import java.io.IOException;

import com.google.protobuf.CodedInputStream;

public interface IFieldReader<T> {
    T read(CodedInputStream input) throws IOException;
}