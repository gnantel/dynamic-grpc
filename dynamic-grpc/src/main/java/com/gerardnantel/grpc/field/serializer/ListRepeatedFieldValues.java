package com.gerardnantel.grpc.field.serializer;

import java.util.Iterator;
import java.util.List;

/**
 * Traverses repeated values through a Java list's iterator.
 */
final class ListRepeatedFieldValues<ElementType> implements RepeatedFieldValues<ElementType> {
    private final List<?> values;
    private final Class<ElementType> elementType;

    ListRepeatedFieldValues(List<?> values, Class<ElementType> elementType) {
        this.values = values;
        this.elementType = elementType;
    }

    @Override
    public boolean isEmpty() {
        return values.isEmpty();
    }

    @Override
    public int size() {
        return values.size();
    }

    @Override
    public Iterator<ElementType> iterator() {
        Iterator<?> iterator = values.iterator();
        return new Iterator<>() {
            @Override
            public boolean hasNext() {
                return iterator.hasNext();
            }

            @Override
            public ElementType next() {
                return elementType.cast(iterator.next());
            }
        };
    }
}
