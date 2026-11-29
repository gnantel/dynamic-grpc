package com.gerardnantel.grpc.field.setter;

import java.lang.reflect.Field;

/**
 * Assigns parsed values directly to a reflected Java field.
 */
public class DefaultFieldSetter<FieldType> implements IFieldSetter<FieldType> {
    private final Field field;

    DefaultFieldSetter(Field field) {
        this.field = field;
    }

    @Override
    public <MessageType> void set(MessageType message, FieldType value) {
        try {
            field.set(message, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
