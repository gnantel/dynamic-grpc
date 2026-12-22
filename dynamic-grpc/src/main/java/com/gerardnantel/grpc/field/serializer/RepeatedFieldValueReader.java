package com.gerardnantel.grpc.field.serializer;

import java.lang.reflect.Field;
import java.util.Collection;
import org.apache.commons.lang3.ClassUtils;

/**
 * Reads collection or array repeated field values without casting primitive arrays to reference arrays.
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

    RepeatedFieldValues<ElementType> read(Object message) {
        Object value = fieldReader.read(message);
        if (value == null) {
            return null;
        }
        if (value instanceof Collection) {
            return new CollectionRepeatedFieldValues<>((Collection<?>) value, elementType);
        }
        return new ArrayRepeatedFieldValues<>(value, elementType);
    }
}
