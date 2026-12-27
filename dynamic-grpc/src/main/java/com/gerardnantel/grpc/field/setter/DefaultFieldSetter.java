package com.gerardnantel.grpc.field.setter;

import java.lang.reflect.Field;

/**
 * Assigns a singular value to the current decoding target.
 */
class DefaultFieldSetter<FieldType> implements IFieldSetter<FieldType> {
    private final DecodedFieldAccessor field;

    DefaultFieldSetter(Field field) {
        this.field = new DecodedFieldAccessor(field);
    }

    @Override
    public <MessageType> void set(MessageType message, FieldType value) {
        try {
            field.write(message, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
