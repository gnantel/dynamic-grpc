package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.protobuf.Any;
import java.lang.reflect.Field;

/**
 * Creates message instances with parser-registry access for protobuf Any fields.
 */
class AnyAwareMessageFactory implements IMessageFactory {
    private static final Field MESSAGE_PARSER_REGISTRY_FIELD;

    static {
        try {
            MESSAGE_PARSER_REGISTRY_FIELD = Any.class.getDeclaredField("messageParserRegistry");
            MESSAGE_PARSER_REGISTRY_FIELD.setAccessible(true);
        } catch (NoSuchFieldException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private final MessageParserRegistry messageParserRegistry;
    private final IMessageFactory delegateMessageFactory;

    AnyAwareMessageFactory(MessageParserRegistry messageParserRegistry, IMessageFactory delegateMessageFactory) {
        this.messageParserRegistry = messageParserRegistry;
        this.delegateMessageFactory = delegateMessageFactory;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <MessageType> MessageType createDefaultInstance(Class<MessageType> messageType) {
        if (Any.class.isAssignableFrom(messageType)) {
            return (MessageType) createAnyInstance((Class<Any>) messageType);
        }
        return delegateMessageFactory.createDefaultInstance(messageType);
    }

    private Any createAnyInstance(Class<Any> messageType) {
        Any any = delegateMessageFactory.createDefaultInstance(messageType);
        setMessageParserRegistry(any);
        return any;
    }

    private void setMessageParserRegistry(Any any) {
        try {
            MESSAGE_PARSER_REGISTRY_FIELD.set(any, messageParserRegistry);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
