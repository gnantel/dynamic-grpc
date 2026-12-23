package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoUnknownFields;
import com.gerardnantel.grpc.utils.ReflectionUtils;
import com.google.protobuf.UnknownFieldSet;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Optional;
import java.util.Set;

/**
 * Identifies the one Java field that can hold a message's unmapped values. It has no protobuf number, so it is validated separately from
 * the fields used for tag dispatch and schema matching.
 */
final class UnknownFieldDiscovery {
    private UnknownFieldDiscovery() {
    }

    static Optional<Field> findTarget(Class<?> messageType) {
        Set<Field> targets = ReflectionUtils.getDeclaredFieldsWithAnnotation(messageType, ProtoUnknownFields.class).keySet();
        if (targets.size() > 1) {
            throw new IllegalArgumentException(
                    messageType.getName() + " declares multiple @ProtoUnknownFields fields; only one is allowed"
            );
        }
        Optional<Field> target = targets.stream().findFirst();
        target.ifPresent(UnknownFieldDiscovery::validate);
        return target;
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

}
