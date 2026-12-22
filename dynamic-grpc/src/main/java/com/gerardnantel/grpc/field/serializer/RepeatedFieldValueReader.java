package com.gerardnantel.grpc.field.serializer;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.List;
import java.util.RandomAccess;
import org.apache.commons.lang3.ClassUtils;

/**
 * Reads list or array repeated field values without casting primitive arrays to reference arrays.
 */
final class RepeatedFieldValueReader<ElementType> {
    private final FieldValueReader<Object> fieldReader;
    private final Class<ElementType> elementType;

    RepeatedFieldValueReader(Field field, Class<ElementType> elementType) {
        fieldReader = new FieldValueReader<>(field, Object.class);
        this.elementType = wrapPrimitive(elementType);
    }

    @SuppressWarnings("unchecked")
    private static <ElementType> Class<ElementType> wrapPrimitive(Class<ElementType> elementType) {
        return (Class<ElementType>) ClassUtils.primitiveToWrapper(elementType);
    }

    IndexedRepeatedValues<ElementType> read(Object message) {
        Object value = fieldReader.read(message);
        return value == null ? null : new IndexedRepeatedValues<>(indexedValues(value), elementType);
    }

    private static Object indexedValues(Object value) {
        if (value instanceof List && !(value instanceof RandomAccess)) {
            return ((List<?>) value).toArray();
        }
        return value;
    }

    static final class IndexedRepeatedValues<ElementType> {
        private final Object values;
        private final Class<ElementType> elementType;

        private IndexedRepeatedValues(Object values, Class<ElementType> elementType) {
            this.values = values;
            this.elementType = elementType;
        }

        boolean isEmpty() {
            return size() == 0;
        }

        int size() {
            return values.getClass().isArray() ? Array.getLength(values) : ((List<?>) values).size();
        }

        ElementType get(int index) {
            Object value = values.getClass().isArray() ? Array.get(values, index) : ((List<?>) values).get(index);
            return elementType.cast(value);
        }

    }
}
