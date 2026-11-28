package com.gerardnantel.grpc.field.parser;

import java.io.IOException;

import com.google.protobuf.CodedInputStream;

public interface IFieldParser {
    <MessageType> void parse(int tag, MessageType message, CodedInputStream input) throws IOException;
}
