package com.gerardnantel.grpc.field.setter;

import com.gerardnantel.grpc.field.RepeatedCollectionStorage;
import java.lang.reflect.Field;
import java.util.Collection;

/**
 * Adds parsed values to collection fields while enforcing their required runtime storage shape.
 */
final class CollectionFieldSetter<ElementType> implements IFieldSetter<ElementType> {
    private final Field field;
    private final RepeatedCollectionStorage storage;

    CollectionFieldSetter(Field field, RepeatedCollectionStorage storage) {
        this.field = field;
        this.storage = storage;
    }

    @Override
    public <MessageType> void fieldEncountered(MessageType message) {
        if (storage != RepeatedCollectionStorage.SET) {
            return;
        }
        try {
            mutableValues(message);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private Collection<ElementType> mutableValues(Object message) throws IllegalAccessException {
        Collection<ElementType> existingValues = existingValues(message);
        if (isReusable(existingValues)) {
            return existingValues;
        }
        return replaceValues(message, existingValues);
    }

    @SuppressWarnings("unchecked")
    private Collection<ElementType> existingValues(Object message) throws IllegalAccessException {
        return (Collection<ElementType>) field.get(message);
    }

    private boolean isReusable(Collection<ElementType> existingValues) {
        return existingValues != null && !storage.requiresNormalization(existingValues);
    }

    private Collection<ElementType> replaceValues(
            Object message,
            Collection<ElementType> existingValues
    ) throws IllegalAccessException {
        Collection<ElementType> replacementValues = storage.createParserCollection();
        if (existingValues != null) {
            replacementValues.addAll(existingValues);
        }
        field.set(message, replacementValues);
        return replacementValues;
    }

    @Override
    public <MessageType> void set(MessageType message, ElementType value) {
        try {
            mutableValues(message).add(value);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
