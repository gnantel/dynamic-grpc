package com.gerardnantel.grpc.utils;

/**
 * Defines indexed storage for values addressed by integer keys.
 */
public interface IIntegerKeyedCollection<T> extends Iterable<T> {
    T get(int key);

    void add(int key, T value);
}
