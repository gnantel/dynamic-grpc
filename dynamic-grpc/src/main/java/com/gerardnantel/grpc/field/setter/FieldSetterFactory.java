package com.gerardnantel.grpc.field.setter;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.RepeatedCollectionStorage;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Selects how parsed protobuf values are assigned to Java fields.
 */
public class FieldSetterFactory {
    @SuppressWarnings("unchecked")
    public <FieldType> IFieldSetter<FieldType> create(FieldMetadata field) {
        // Here we want the real field type and not the effective field type
        Class<?> rawFieldType = field.getField().getType();
        if (RepeatedCollectionStorage.isRepeatedCollection(rawFieldType)) {
            RepeatedCollectionStorage collectionStorage = RepeatedCollectionStorage.forDeclaredType(rawFieldType);
            RepeatedCollectionStorage.validateParserStorage(field);
            return new CollectionFieldSetter<>(field.getField(), collectionStorage);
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
