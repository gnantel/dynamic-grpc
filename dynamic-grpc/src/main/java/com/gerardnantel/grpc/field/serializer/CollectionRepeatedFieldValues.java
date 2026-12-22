package com.gerardnantel.grpc.field.serializer;

import java.util.Collection;
import java.util.Iterator;

/**
 * Adapts Java collections to repeated-field iteration and size operations.
 */
final class CollectionRepeatedFieldValues<ElementType> implements RepeatedFieldValues<ElementType> {
    private final Collection<?> values;
    private final Class<ElementType> elementType;

    CollectionRepeatedFieldValues(Collection<?> values, Class<ElementType> elementType) {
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
