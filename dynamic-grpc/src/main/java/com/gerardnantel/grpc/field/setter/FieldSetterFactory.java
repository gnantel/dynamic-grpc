package com.gerardnantel.grpc.field.setter;

import com.gerardnantel.grpc.field.CollectionImplementation;
import com.gerardnantel.grpc.field.FieldMetadata;
import com.google.common.reflect.TypeToken;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Selects assignment by the declared Java field type. A collection receives individual elements, while a singular field receives its
 * decoded value directly, whether or not it has a wire tag.
 */
public class FieldSetterFactory {
    @SuppressWarnings("unchecked")
    public <FieldType> IFieldSetter<FieldType> create(Field field, TypeToken<?> resolvedFieldType) {
        return create(field, resolvedFieldType, new DecodedFieldAccessor(field));
    }

    @SuppressWarnings("unchecked")
    public <FieldType> IFieldSetter<FieldType> create(
            Field field,
            TypeToken<?> resolvedFieldType,
            DecodedFieldAccessor accessor
    ) {
        Class<?> rawFieldType = field.getType();
        if (FieldMetadata.isRepeatedCollectionType(rawFieldType)) {
            return new CollectionFieldSetter<>(field, CollectionImplementation.forFieldType(resolvedFieldType.getRawType()));
        }
        if (Map.class.isAssignableFrom(rawFieldType)) {
            return (IFieldSetter<FieldType>) new MapFieldSetter<>(field, resolvedFieldType);
        }
        return new DefaultFieldSetter<>(accessor);
    }
}
