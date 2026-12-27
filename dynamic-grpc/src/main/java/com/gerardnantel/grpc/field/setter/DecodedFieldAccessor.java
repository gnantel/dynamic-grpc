package com.gerardnantel.grpc.field.setter;

import java.lang.reflect.Field;
import java.lang.reflect.RecordComponent;

/** A decoded value belongs either to a mutable instance field or to a canonical constructor argument, never to a record's final field. */
public final class DecodedFieldAccessor {
    private final Field field;
    private final int componentIndex;

    public DecodedFieldAccessor(Field field) {
        this.field = field;
        componentIndex = componentIndex(field);
    }

    private static int componentIndex(Field field) {
        RecordComponent[] components = field.getDeclaringClass().getRecordComponents();
        if (components == null) {
            return -1;
        }
        for (int index = 0; index < components.length; index++) {
            if (components[index].getName().equals(field.getName())) {
                return index;
            }
        }
        return -1;
    }

    public Object read(Object target) throws IllegalAccessException {
        return isInstanceField() ? field.get(target) : ((Object[]) target)[componentIndex];
    }

    private boolean isInstanceField() {
        return componentIndex < 0;
    }

    public void write(Object target, Object value) throws IllegalAccessException {
        if (isInstanceField()) {
            field.set(target, value);
        } else {
            ((Object[]) target)[componentIndex] = value;
        }
    }
}
