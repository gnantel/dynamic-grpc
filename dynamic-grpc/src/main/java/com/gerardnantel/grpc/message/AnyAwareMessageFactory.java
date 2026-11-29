package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.Any;

/**
 * Creates message instances with parser-registry access for protobuf Any fields.
 */
public class AnyAwareMessageFactory implements IMessageFactory {
    private final MessageParserRegistry messageParserRegistry;
    private final IMessageFactory delegateMessageFactory;

    public AnyAwareMessageFactory(MessageParserRegistry messageParserRegistry, IMessageFactory delegateMessageFactory) {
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
        any.setMessageParserRegistry(messageParserRegistry);
        return any;
    }
}
