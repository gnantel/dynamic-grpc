package com.gerardnantel.grpc.field.serializer;

import java.lang.reflect.Array;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Traverses primitive or reference arrays through reflection without unsafe array casts.
 */
final class ArrayRepeatedFieldValues<ElementType> implements RepeatedFieldValues<ElementType> {
    private final Object values;
    private final Class<ElementType> elementType;
    private final int size;

    ArrayRepeatedFieldValues(Object values, Class<ElementType> elementType) {
        this.values = values;
        this.elementType = elementType;
        size = Array.getLength(values);
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public Iterator<ElementType> iterator() {
        return new Iterator<>() {
            private int index;

            @Override
            public boolean hasNext() {
                return index < size;
            }

            @Override
            public ElementType next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                return elementType.cast(Array.get(values, index++));
            }
        };
    }
}
