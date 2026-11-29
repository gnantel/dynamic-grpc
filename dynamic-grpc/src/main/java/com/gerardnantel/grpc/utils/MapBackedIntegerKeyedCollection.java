package com.gerardnantel.grpc.utils;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.annotation.Nonnull;

/** Stores sparse integer-keyed values in a map-backed collection. */
public class MapBackedIntegerKeyedCollection<T> implements IIntegerKeyedCollection<T> {
    private final Map<Integer, T> map;

    public MapBackedIntegerKeyedCollection(int initialSize) {
        map = new LinkedHashMap<>(initialSize);
    }

    @Override
    public T get(int key) {
        return map.get(key);
    }

    @Override
    public void add(int key, T value) {
        map.put(key, value);
    }

    @Override
    @Nonnull
    public Iterator<T> iterator() {
        return map.values()
                .iterator();
    }
}
