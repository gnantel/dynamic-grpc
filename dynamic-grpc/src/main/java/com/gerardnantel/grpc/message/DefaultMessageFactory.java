package com.gerardnantel.grpc.message;

/** Creates mapped message instances through their no-argument constructors. */
public class DefaultMessageFactory implements IMessageFactory {
    @Override
    public <MessageType> MessageType createDefaultInstance(Class<MessageType> messageType) {
        try {
            return messageType.getDeclaredConstructor()
                    .newInstance();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
