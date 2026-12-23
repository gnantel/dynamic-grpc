package com.gerardnantel.grpc.field.setter;

import com.gerardnantel.grpc.field.FieldMetadata;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Selects assignment by the declared Java field type. A collection receives individual elements, while a singular field receives its
 * decoded value directly, whether or not it has a wire tag.
 */
public class FieldSetterFactory {
    @SuppressWarnings("unchecked")
    public <FieldType> IFieldSetter<FieldType> create(Field field) {
        Class<?> rawFieldType = field.getType();
        if (FieldMetadata.isRepeatedCollectionType(rawFieldType)) {
            return new CollectionFieldSetter<>(field);
        }
        if (Map.class.isAssignableFrom(rawFieldType)) {
            return (IFieldSetter<FieldType>) newMapFieldSetter(field);
        }
        return new DefaultFieldSetter<>(field);
    }

    private <KeyType, ValueType> MapFieldSetter<KeyType, ValueType> newMapFieldSetter(Field field) {
        return new MapFieldSetter<>(field);
    }
}
