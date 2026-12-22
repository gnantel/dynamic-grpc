package com.gerardnantel.grpc.utils;

import java.util.Iterator;

/**
 * Stores integer-keyed values in a compact array-backed collection.
 */
class ArrayBackedIntegerKeyedCollection<T> implements IIntegerKeyedCollection<T> {
    private final Object[] elements;

    ArrayBackedIntegerKeyedCollection(int length) {
        elements = new Object[length];
    }

    @Override
    @SuppressWarnings("unchecked")
    public T get(int key) {
        return key >= 0 && key < elements.length ? (T) elements[key] : null;
    }

    @Override
    public void add(int key, T value) {
        elements[key] = value;
    }

    @Override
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
            while ((position < elements.length) && (elements[position] == null)) {
                ++position;
            }
        }
    }
}
