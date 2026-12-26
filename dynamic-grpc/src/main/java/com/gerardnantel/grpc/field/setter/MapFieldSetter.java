package com.gerardnantel.grpc.field.setter;

import com.gerardnantel.grpc.field.MapEntry;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Adds decoded entries to initialized maps or to parser-owned storage when the original map is absent or immutable.
 */
final class MapFieldSetter<K, V> extends ContainerFieldSetter<Map<K, V>, MapEntry<K, V>> {
    MapFieldSetter(Field field) {
        super(field);
    }

    @Override
    Map<K, V> storageFor(Map<K, V> original) {
        return original == null ? new HashMap<>() : original;
    }

    @Override
    void add(Map<K, V> target, MapEntry<K, V> entry) {
        target.put(entry.getKey(), entry.getValue());
    }

    @Override
    Map<K, V> mutableCopy(Map<K, V> original) {
        return new HashMap<>(original);
    }
}
