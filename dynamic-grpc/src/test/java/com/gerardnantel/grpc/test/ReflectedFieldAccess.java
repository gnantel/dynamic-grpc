package com.gerardnantel.grpc.test;

import java.lang.reflect.Field;
import org.apache.commons.lang3.reflect.FieldUtils;

/**
 * Reads and writes private fields for focused reflection-based tests.
 */
public final class ReflectedFieldAccess {
    private ReflectedFieldAccess() {
    }

    public static <T> T read(Object target, String fieldName, Class<T> fieldType) throws Exception {
        return fieldType.cast(getAccessibleDeclaredField(target, fieldName).get(target));
    }

    private static Field getAccessibleDeclaredField(Object target, String fieldName) throws Exception {
        Field field = FieldUtils.getField(target.getClass(), fieldName, true);
        if (field == null) {
            throw new NoSuchFieldException(fieldName);
        }
        return field;
    }

    public static void write(Object target, String fieldName, Object value) throws Exception {
        getAccessibleDeclaredField(target, fieldName).set(target, value);
    }
}
