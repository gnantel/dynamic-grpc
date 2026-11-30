package com.gerardnantel.grpc.message;

/**
 * Defines how mapped Java message instances are created.
 */
interface IMessageFactory {
    <MessageType> MessageType createDefaultInstance(Class<MessageType> messageType);
}
