package com.gerardnantel.grpc.field.setter;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Appends parsed repeated values to Java list fields.
 */
public class ListFieldSetter<ElementType> implements IFieldSetter<ElementType> {
    private final Field field;

    ListFieldSetter(Field field) {
        this.field = field;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <MessageType> void set(MessageType message, ElementType value) {
        try {
            List<ElementType> list = (List<ElementType>) field.get(message);
            if (list == null) {
                list = new ArrayList<>();
                field.set(message, list);
            }
            list.add(value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
