package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.protobuf.Any;

/**
 * Creates message instances with parser-registry access for protobuf Any fields.
 */
class AnyAwareMessageFactory implements IMessageFactory {
    private final MessageParserRegistry messageParserRegistry;
    private final IMessageFactory delegateMessageFactory;

    AnyAwareMessageFactory(MessageParserRegistry messageParserRegistry, IMessageFactory delegateMessageFactory) {
        this.messageParserRegistry = messageParserRegistry;
        this.delegateMessageFactory = delegateMessageFactory;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <MessageType> MessageType createDefaultInstance(Class<MessageType> messageType) {
        if (messageType == Any.class) {
            return (MessageType) new RegistryBackedAny(messageParserRegistry);
        }
        return delegateMessageFactory.createDefaultInstance(messageType);
    }
}
