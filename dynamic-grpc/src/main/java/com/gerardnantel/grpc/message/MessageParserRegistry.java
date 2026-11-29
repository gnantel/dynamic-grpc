package com.gerardnantel.grpc.message;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Stores message parsers by Java type and protobuf type URL.
 */
public class MessageParserRegistry {
    private Map<Type, MessageParser<?>> parsersByMessageType = new ConcurrentHashMap<>();
    private Map<String, MessageParser<?>> parsersByMessageTypeUrl = new ConcurrentHashMap<>();

    @SuppressWarnings("unchecked")
    public <T> MessageParser<T> getForType(Type type) {
        MessageParser<T> parser = (MessageParser<T>) parsersByMessageType.get(type);
        if (parser == null) {
            throw new IllegalArgumentException(
                    "No message parser has been registered for message type "
                            + type
            );
        }
        return parser;
    }

    @SuppressWarnings("unchecked")
    public <T> MessageParser<T> getForTypeUrl(String typeUrl) {
        MessageParser<T> parser = (MessageParser<T>) parsersByMessageTypeUrl.get(typeUrl);
        if (parser == null) {
            throw new IllegalArgumentException(
                    "No message parser has been registered for message type URL "
                            + typeUrl
            );
        }
        return parser;
    }

    <T> void register(MessageMetadata messageMetadata, MessageParser<T> parser) {
        parsersByMessageType.put(messageMetadata.getType(), parser);
        parsersByMessageTypeUrl.put(messageMetadata.getTypeUrl(), parser);
    }
}
