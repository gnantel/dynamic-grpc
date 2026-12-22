package com.gerardnantel.grpc.field.setter;

/**
 * Defines how a parsed value is assigned to a Java message field.
 */
public interface IFieldSetter<ValueType> {
    default <MessageType> void fieldEncountered(MessageType message) {
    }

    <MessageType> void set(MessageType message, ValueType value);
}
