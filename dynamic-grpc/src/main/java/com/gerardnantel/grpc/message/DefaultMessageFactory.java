package com.gerardnantel.grpc.message;

public class DefaultMessageFactory implements IMessageFactory {
    @Override
    public <MessageType> MessageType createDefaultInstance(Class<MessageType> messageType) {
        try {
            return messageType.newInstance();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
