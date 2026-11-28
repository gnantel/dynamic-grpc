package com.gerardnantel.grpc.field.setter;

public interface IFieldSetter<ValueType> {
    <MessageType> void set(MessageType message, ValueType value);
}
