package com.gerardnantel.grpc.message;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Stores message writers by Java type.
 */
public class MessageWriterRegistry {
    private Map<Type, MessageWriter<?>> writersByMessageType = new ConcurrentHashMap<>();

    @SuppressWarnings("unchecked")
    public <MessageType> MessageWriter<MessageType> getForType(Type messageType) {
        MessageWriter<MessageType> writer = (MessageWriter<MessageType>) writersByMessageType.get(messageType);
        if (writer == null) {
            throw new IllegalArgumentException(
                    "No field has been registered for message type "
                            + messageType
            );
        }
        return writer;
    }

    <T> void register(Type messageType, MessageWriter<T> parser) {
        writersByMessageType.put(messageType, parser);
    }
}
