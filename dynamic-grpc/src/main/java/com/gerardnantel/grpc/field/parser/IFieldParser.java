package com.gerardnantel.grpc.field.parser;

import java.io.IOException;

/**
 * Defines how a protobuf field is parsed into a Java message.
 */
public interface IFieldParser {
    <MessageType> void parse(MessageParsingContext<MessageType> parsingContext) throws IOException;
}
