package com.gerardnantel.grpc.utils;

import java.util.Iterator;
import org.springframework.lang.NonNull;

/**
 * Stores integer-keyed values in a compact array-backed collection.
 */
public class ArrayBackedIntegerKeyedCollection<T> implements IIntegerKeyedCollection<T> {
    private final Object[] elements;

    ArrayBackedIntegerKeyedCollection(int length) {
        elements = new Object[length];
    }

    @Override
    @SuppressWarnings("unchecked")
    public T get(int key) {
        return (T) elements[key];
    }

    @Override
    public void add(int key, T value) {
        elements[key] = value;
    }

    @Override
    @NonNull
    public Iterator<T> iterator() {
        return new NullSkippingArrayIterator<>(elements);
    }

    private static class NullSkippingArrayIterator<T> implements Iterator<T> {
        private final Object[] elements;

        private int position;

        NullSkippingArrayIterator(Object[] elements) {
            this.elements = elements;
            if (elements[position] == null) {
                advanceToNextNonNullElement();
            }
        }

        @Override
        public boolean hasNext() {
            return position < elements.length;
        }

        @Override
        @SuppressWarnings("unchecked")
        public T next() {
            T element = (T) elements[position];
            advanceToNextNonNullElement();
            return element;
        }

        private void advanceToNextNonNullElement() {
            ++position;
            while ((position < elements.length)
                    && (elements[position] == null)) {
                ++position;
            }
        }
    }
}
