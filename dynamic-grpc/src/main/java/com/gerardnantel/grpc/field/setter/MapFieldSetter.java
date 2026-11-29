package com.gerardnantel.grpc.field.setter;

import com.gerardnantel.grpc.field.MapEntry;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Adds decoded protobuf map entries to Java map fields.
 */
public class MapFieldSetter<KeyType, ValueType> implements IFieldSetter<MapEntry<KeyType, ValueType>> {
    private final Field field;

    MapFieldSetter(Field field) {
        this.field = field;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <MessageType> void set(MessageType message, MapEntry<KeyType, ValueType> mapEntry) {
        try {
            Map<KeyType, ValueType> map = (Map<KeyType, ValueType>) field.get(message);
            if (map == null) {
                map = new HashMap<>();
                field.set(message, map);
            }
            map.put(mapEntry.getKey(), mapEntry.getValue());
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
