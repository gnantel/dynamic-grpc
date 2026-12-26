package com.gerardnantel.grpc.field;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/** Selects the map implementation used for both absent storage and immutable initializers. Sorted copies retain their comparator. */
public enum MapImplementation {
    HASH_MAP(HashMap.class),
    LINKED_HASH_MAP(LinkedHashMap.class),
    TREE_MAP(TreeMap.class);

    private final Class<?> implementationClass;

    MapImplementation(Class<?> implementationClass) {
        this.implementationClass = implementationClass;
    }

    public static MapImplementation forFieldType(Class<?> fieldType) {
        if (SortedMap.class.isAssignableFrom(fieldType)) {
            return TREE_MAP;
        }
        return fieldType == LinkedHashMap.class ? LINKED_HASH_MAP : HASH_MAP;
    }

    public Class<?> implementationClass() {
        return implementationClass;
    }

    public <K, V> Map<K, V> createMap() {
        return switch (this) {
            case HASH_MAP -> new HashMap<>();
            case LINKED_HASH_MAP -> new LinkedHashMap<>();
            case TREE_MAP -> new TreeMap<>();
        };
    }

    public <K, V> Map<K, V> copyMap(Map<K, V> original) {
        if (this == TREE_MAP) {
            return new TreeMap<>((SortedMap<K, V>) original);
        }
        Map<K, V> copy = createMap();
        copy.putAll(original);
        return copy;
    }
}
