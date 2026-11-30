package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.protobuf.Any;

/**
 * Initializes decoded protobuf Any values with the internal parser registry.
 */
public final class ParsedAny extends Any {
    ParsedAny(MessageParserRegistry messageParserRegistry) {
        super(messageParserRegistry);
    }
}
