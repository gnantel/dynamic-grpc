package com.gerardnantel.grpc.field.setter;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Appends decoded elements to Java lists and sets. Lists keep their existing implementation. Sets need insertion order and mutability, so
 * the first element triggers a copy only if the initializer did not already provide a LinkedHashSet.
 */
final class CollectionFieldSetter<ElementType> implements IFieldSetter<ElementType> {
    private final Field field;
    private final boolean setField;

    CollectionFieldSetter(Field field) {
        this.field = field;
        setField = Set.class.isAssignableFrom(field.getType());
    }

    @Override
    public <MessageType> void set(MessageType message, ElementType value) {
        try {
            valuesForAppend(message).add(value);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException(exception);
        }
    }

    @SuppressWarnings("unchecked")
    private Collection<ElementType> valuesForAppend(Object message) throws IllegalAccessException {
        Collection<ElementType> values = (Collection<ElementType>) field.get(message);
        if (values == null) {
            values = setField ? new LinkedHashSet<>() : new ArrayList<>();
        } else if (setField && !(values instanceof LinkedHashSet<?>)) {
            values = new LinkedHashSet<>(values);
        } else {
            return values;
        }
        field.set(message, values);
        return values;
    }
}
