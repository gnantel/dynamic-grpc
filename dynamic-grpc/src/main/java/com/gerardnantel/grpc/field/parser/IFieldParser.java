package com.gerardnantel.grpc.field.parser;

import com.google.protobuf.CodedInputStream;
import java.io.IOException;

/**
 * Defines how a protobuf field is parsed into a Java message.
 */
public interface IFieldParser {
    <MessageType> void parse(
            int tag,
            MessageType message,
            CodedInputStream input,
            RepeatedFieldParsingContext arrayParsingContext
    ) throws IOException;
}
