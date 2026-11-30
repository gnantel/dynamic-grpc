package com.gerardnantel.grpc.test;

import java.lang.reflect.Field;

/**
 * Reads and writes private fields for focused reflection-based tests.
 */
public final class ReflectedFieldAccess {
    private ReflectedFieldAccess() {
    }

    public static <T> T read(Object target, String fieldName, Class<T> fieldType) throws Exception {
        return fieldType.cast(getAccessibleDeclaredField(target, fieldName).get(target));
    }

    public static void write(Object target, String fieldName, Object value) throws Exception {
        getAccessibleDeclaredField(target, fieldName).set(target, value);
    }

    private static Field getAccessibleDeclaredField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field;
    }
}
