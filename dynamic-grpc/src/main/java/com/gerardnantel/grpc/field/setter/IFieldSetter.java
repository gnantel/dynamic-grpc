package com.gerardnantel.grpc.field.setter;

/**
 * Assigns one decoded value to a Java message. A singular field receives the value directly, while a repeated collection receives one
 * element at a time. An empty packed block has no values to assign.
 */
public interface IFieldSetter<ValueType> {
    <MessageType> void set(MessageType message, ValueType value);
}
