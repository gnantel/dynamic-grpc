package com.gerardnantel.grpc.message;

public interface IMessageFactory {
    <MessageType> MessageType createDefaultInstance(Class<MessageType> messageType);
}
