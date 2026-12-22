package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoUnknownFields;
import com.gerardnantel.grpc.field.serializer.FieldValueReader;
import com.gerardnantel.grpc.field.setter.DefaultFieldSetter;
import com.gerardnantel.grpc.utils.ReflectionUtils;
import com.google.protobuf.UnknownFieldSet;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Set;

/**
 * Binds a message's optional destination for unmapped values. Unlike a numbered field, this member represents the entire set of unknown
 * tags and must never participate in field-number dispatch.
 */
final class UnknownFieldBinding {
    private final FieldValueReader<UnknownFieldSet> reader;
    private final DefaultFieldSetter<UnknownFieldSet> setter;

    private UnknownFieldBinding(Field field) {
        reader = new FieldValueReader<>(field, UnknownFieldSet.class);
        setter = new DefaultFieldSetter<>(field);
    }

    static UnknownFieldBinding discover(Class<?> messageType) {
        Set<Field> targets = ReflectionUtils.getDeclaredFieldsWithAnnotation(messageType, ProtoUnknownFields.class).keySet();
        if (targets.isEmpty()) {
            return null;
        }
        if (targets.size() > 1) {
            throw new IllegalArgumentException(
                    messageType.getName() + " declares multiple @ProtoUnknownFields fields; only one is allowed"
            );
        }
        Field target = targets.iterator().next();
        validate(target);
        return new UnknownFieldBinding(target);
    }

    private static void validate(Field target) {
        String location = target.getDeclaringClass().getName() + "." + target.getName();
        if (target.isAnnotationPresent(ProtoField.class)) {
            throw new IllegalArgumentException(location + " cannot combine @ProtoUnknownFields with @ProtoField");
        }
        if (target.getType() != UnknownFieldSet.class) {
            throw new IllegalArgumentException(
                    location + " annotated with @ProtoUnknownFields must have type " + UnknownFieldSet.class.getName()
            );
        }
        if (Modifier.isStatic(target.getModifiers()) || Modifier.isFinal(target.getModifiers())) {
            throw new IllegalArgumentException(location + " annotated with @ProtoUnknownFields must be a writable instance field");
        }
    }

    void assign(Object message, UnknownFieldSet values) {
        setter.set(message, values);
    }

    UnknownFieldSet read(Object message) {
        UnknownFieldSet values = reader.read(message);
        return values == null ? UnknownFieldSet.getDefaultInstance() : values;
    }
}
