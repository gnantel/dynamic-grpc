package com.gerardnantel.grpc.field.setter;

import java.lang.reflect.Field;
import java.lang.reflect.RecordComponent;

/** Reads and writes a decoded value in either an instance field or a constructor argument array. */
public final class DecodedFieldAccessor {
    private final Field field;
    private final int argumentIndex;

    public DecodedFieldAccessor(Field field) {
        this(field, componentIndex(field));
    }

    public DecodedFieldAccessor(Field field, int argumentIndex) {
        this.field = field;
        this.argumentIndex = argumentIndex;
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
        return isInstanceField() ? field.get(target) : ((Object[]) target)[argumentIndex];
    }

    private boolean isInstanceField() {
        return argumentIndex < 0;
    }

    public void write(Object target, Object value) throws IllegalAccessException {
        if (isInstanceField()) {
            field.set(target, value);
        } else {
            ((Object[]) target)[argumentIndex] = value;
        }
    }
}
