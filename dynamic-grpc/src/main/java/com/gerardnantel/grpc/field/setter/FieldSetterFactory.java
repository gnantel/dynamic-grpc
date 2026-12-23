package com.gerardnantel.grpc.field.setter;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.google.protobuf.UnknownFieldSet;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Selects how parsed protobuf values are assigned to Java fields.
 */
public class FieldSetterFactory {
    public static IFieldSetter<UnknownFieldSet> createUnknownFieldSetter(Field target) {
        return new DefaultFieldSetter<>(target);
    }

    @SuppressWarnings("unchecked")
    public <FieldType> IFieldSetter<FieldType> create(FieldMetadata field) {
        // Here we want the real field type and not the effective field type
        Class<?> rawFieldType = field.getField().getType();
        if (FieldMetadata.isRepeatedCollectionType(rawFieldType)) {
            return new CollectionFieldSetter<>(field.getField());
        }
        if (Map.class.isAssignableFrom(rawFieldType)) {
            return (IFieldSetter<FieldType>) newMapFieldSetter(field.getField());
        }
        return new DefaultFieldSetter<>(field.getField());
    }

    private <KeyType, ValueType> MapFieldSetter<KeyType, ValueType> newMapFieldSetter(Field field) {
        return new MapFieldSetter<>(field);
    }
}
