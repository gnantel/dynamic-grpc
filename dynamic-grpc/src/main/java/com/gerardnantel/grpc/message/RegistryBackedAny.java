package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.protobuf.Any;
import com.google.protobuf.InvalidProtocolBufferException;

/**
 * Represents a protobuf Any value that decodes its payload through the internal message-parser registry.
 */
public final class RegistryBackedAny extends Any {
    private final MessageParserRegistry messageParserRegistry;

    RegistryBackedAny(MessageParserRegistry messageParserRegistry) {
        this.messageParserRegistry = messageParserRegistry;
    }

    @Override
    protected Object parseValue() throws InvalidProtocolBufferException {
        MessageParser<?> messageParser = messageParserRegistry.getForTypeUrl(getTypeUrl());
        ProtoMessageLite<?> messageLite = messageParser.parseFrom(getRawBytes());
        return messageLite.getParsedInstance();
    }
}
