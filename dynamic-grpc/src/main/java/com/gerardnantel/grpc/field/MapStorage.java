package com.gerardnantel.grpc.field;

import com.google.common.reflect.TypeToken;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;

/** Selects the map implementation used for both absent storage and immutable initializers. Sorted copies retain their comparator. */
public enum MapStorage {
    HASH(HashMap.class),
    INSERTION_ORDERED(LinkedHashMap.class),
    SORTED(TreeMap.class);

    private final Class<?> implementation;

    MapStorage(Class<?> implementation) {
        this.implementation = implementation;
    }

    public static Optional<String> assignmentMismatch(TypeToken<?> declaration) {
        Class<?> type = declaration.getRawType();
        MapStorage storage = forType(type);
        if (storage.isIncompatibleWith(type)) {
            return Optional.of(
                    "declares map Java type " + declaration.getType().getTypeName() + " which cannot accept parser-created "
                            + storage.implementation.getName() + "; declare a compatible " + Map.class.getName() + " type"
            );
        }
        if (storage == SORTED && defaultKey(declaration) == null) {
            return Optional.of("requires a sorted map key of type String, Boolean, Integer or Long: " + declaration);
        }
        return Optional.empty();
    }

    public static MapStorage forType(Class<?> type) {
        if (SortedMap.class.isAssignableFrom(type)) {
            return SORTED;
        }
        return type == LinkedHashMap.class ? INSERTION_ORDERED : HASH;
    }

    private boolean isIncompatibleWith(Class<?> type) {
        return !type.isAssignableFrom(implementation);
    }

    public static Object defaultKey(TypeToken<?> declaration) {
        Class<?> key = declaration.resolveType(Map.class.getTypeParameters()[0]).getRawType();
        return FieldMappingDefaults.mapKeyDefault(key);
    }

    public <K, V> Map<K, V> create() {
        return switch (this) {
            case HASH -> new HashMap<>();
            case INSERTION_ORDERED -> new LinkedHashMap<>();
            case SORTED -> new TreeMap<>();
        };
    }

    public <K, V> Map<K, V> copy(Map<K, V> original) {
        if (this == SORTED) {
            return new TreeMap<>((SortedMap<K, V>) original);
        }
        Map<K, V> copy = create();
        copy.putAll(original);
        return copy;
    }
}
