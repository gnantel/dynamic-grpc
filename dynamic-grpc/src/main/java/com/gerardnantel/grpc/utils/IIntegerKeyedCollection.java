package com.gerardnantel.grpc.utils;

public interface IIntegerKeyedCollection<T> extends Iterable<T> {
    T get(int key);

    void add(int key, T value);
}
