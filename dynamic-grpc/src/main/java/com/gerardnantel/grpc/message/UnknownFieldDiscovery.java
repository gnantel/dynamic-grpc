package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.ProtoUnknownFields;
import com.gerardnantel.grpc.utils.ReflectionUtils;
import com.google.protobuf.UnknownFieldSet;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Selects the Java field that retains unmapped values. Its type is sufficient when the choice is unambiguous: the destination has no wire
 * number and needs no protobuf descriptor. An explicit selection always wins, including when it needs to report a declaration error.
 */
final class UnknownFieldDiscovery {
    private UnknownFieldDiscovery() {
    }

    static Optional<Field> findTarget(Class<?> messageType) {
        return explicitTarget(messageType).or(() -> inferredTarget(messageType));
    }

    private static Optional<Field> explicitTarget(Class<?> messageType) {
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
        if (isReadOnlyOrShared(target)) {
            throw new IllegalArgumentException(location + " annotated with @ProtoUnknownFields must be a writable instance field");
        }
    }

    private static boolean isReadOnlyOrShared(Field field) {
        return Modifier.isStatic(field.getModifiers()) || Modifier.isFinal(field.getModifiers());
    }

    private static Optional<Field> inferredTarget(Class<?> messageType) {
        if (messageType.getDeclaredAnnotation(ProtoMessage.class) == null) {
            return Optional.empty();
        }
        List<Field> candidates = Arrays.stream(messageType.getDeclaredFields())
                .filter(field -> field.getType() == UnknownFieldSet.class)
                .filter(UnknownFieldDiscovery::isEligibleForInference)
                .toList();
        if (candidates.size() > 1) {
            throw new IllegalArgumentException(
                    messageType.getName() + " declares multiple eligible UnknownFieldSet fields; select one with @ProtoUnknownFields"
            );
        }
        Optional<Field> target = candidates.stream().findFirst();
        target.ifPresent(field -> field.setAccessible(true));
        return target;
    }

    private static boolean isEligibleForInference(Field field) {
        return !isExcludedFromInference(field);
    }

    private static boolean isExcludedFromInference(Field field) {
        return isReadOnlyOrShared(field)
                || field.isSynthetic()
                || Modifier.isTransient(field.getModifiers())
                || field.isAnnotationPresent(ProtoField.class);
    }
}
