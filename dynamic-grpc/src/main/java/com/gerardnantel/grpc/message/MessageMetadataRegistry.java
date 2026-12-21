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

    MessageMetadataRegistry copyForValidation() {
        MessageMetadataRegistry copy = new MessageMetadataRegistry();
        messageMetadataByType.values().stream().map(MessageMetadata::copyForValidation).forEach(copy::register);
        return copy;
    }

    void register(MessageMetadata messageMetadata) {
        messageMetadataByType.put(messageMetadata.getType(), messageMetadata);
    }

    void registerMessageTypesFrom(MessageMetadataRegistry source, Iterable<Type> messageTypes) {
        for (Type messageType : messageTypes) {
            register(source.getForType(messageType));
        }
    }
}
