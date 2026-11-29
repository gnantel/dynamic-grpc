package com.gerardnantel.grpc.field.parser;

import com.google.protobuf.CodedInputStream;
import java.io.IOException;

public interface IFieldParser {
    <MessageType> void parse(int tag, MessageType message, CodedInputStream input) throws IOException;
}
