package com.gerardnantel.grpc.message;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

/**
 * Stores discovered message metadata by Java type.
 */
public class MessageMetadataRegistry {
    private final Map<Type, MessageMetadata> messageMetadataByType = new HashMap<>();

    boolean containsForType(Type type) {
        return messageMetadataByType.containsKey(type);
    }

    public MessageMetadata getForType(Type type) {
        return messageMetadataByType.get(type);
    }

    void register(MessageMetadata messageMetadata) {
        messageMetadataByType.put(messageMetadata.getType(), messageMetadata);
    }

    MessageMetadataRegistry copy() {
        MessageMetadataRegistry copy = new MessageMetadataRegistry();
        copy.messageMetadataByType.putAll(messageMetadataByType);
        return copy;
    }

    void registerMessageTypesFrom(MessageMetadataRegistry source, Iterable<Type> messageTypes) {
        for (Type messageType : messageTypes) {
            register(source.getForType(messageType));
        }
    }
}
