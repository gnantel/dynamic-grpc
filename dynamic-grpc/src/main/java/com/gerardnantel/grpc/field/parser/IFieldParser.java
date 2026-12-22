package com.gerardnantel.grpc.field.parser;

import java.io.IOException;

/**
 * Defines how a protobuf field is parsed into a Java message.
 */
public interface IFieldParser {
    default <MessageType> void fieldEncountered(MessageParsingContext<MessageType> parsingContext) {
    }

    <MessageType> void parse(MessageParsingContext<MessageType> parsingContext) throws IOException;
}
