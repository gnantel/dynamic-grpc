package com.gerardnantel.grpc.field.setter;

import com.gerardnantel.grpc.field.FieldMappingDefaults;
import com.gerardnantel.grpc.field.MapEntry;
import com.gerardnantel.grpc.field.MapImplementation;
import com.google.common.reflect.TypeToken;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Adds decoded entries to initialized maps or to parser-owned storage when the original map is absent or immutable.
 */
final class MapFieldSetter<K, V> extends ContainerFieldSetter<Map<K, V>, MapEntry<K, V>> {
    private final MapImplementation implementation;
    private final K defaultKey;

    @SuppressWarnings("unchecked")
    MapFieldSetter(Field field, TypeToken<?> resolvedMapType) {
        super(field);
        implementation = MapImplementation.forFieldType(resolvedMapType.getRawType());
        defaultKey = (K) FieldMappingDefaults.mapKeyDefault(resolvedMapType);
    }

    @Override
    Map<K, V> storageFor(Map<K, V> original) {
        return original == null ? implementation.createMap() : original;
    }

    @Override
    void add(Map<K, V> target, MapEntry<K, V> entry) {
        K key = entry.getKey();
        target.put(key == null ? defaultKey : key, entry.getValue());
    }

    @Override
    Map<K, V> mutableCopy(Map<K, V> original) {
        return implementation.copyMap(original);
    }
}
