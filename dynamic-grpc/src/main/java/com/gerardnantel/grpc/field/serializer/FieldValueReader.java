package com.gerardnantel.grpc.field.serializer;

import java.lang.reflect.Field;
import org.apache.commons.lang3.ClassUtils;

/**
 * Reads reflected field values after validating their resolved raw Java type.
 */
public final class FieldValueReader<ValueType> {
    private final Field field;
    private final Class<ValueType> expectedType;

    public FieldValueReader(Field field, Class<ValueType> expectedType) {
        this.field = field;
        this.expectedType = wrapPrimitive(expectedType);
    }

    @SuppressWarnings("unchecked")
    private static <ValueType> Class<ValueType> wrapPrimitive(Class<ValueType> expectedType) {
        return (Class<ValueType>) ClassUtils.primitiveToWrapper(expectedType);
    }

    public ValueType read(Object message) {
        try {
            Object value = field.get(message);
            return value == null ? null : cast(value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private ValueType cast(Object value) {
        return expectedType.cast(value);
    }
}
