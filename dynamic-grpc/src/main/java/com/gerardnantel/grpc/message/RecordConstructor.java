package com.gerardnantel.grpc.message;

import com.google.common.base.Defaults;
import com.google.protobuf.InvalidProtocolBufferException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Binds a record's canonical constructor in component order, independently of field numbers and wire order. Each parse starts with its own
 * Java defaults so compact constructors can distinguish absent references from present values.
 */
final class RecordConstructor<T> {
    private final Constructor<T> constructor;
    private final Object[] defaults;

    RecordConstructor(Class<T> type) {
        Class<?>[] parameterTypes = Arrays.stream(type.getRecordComponents()).map(RecordComponent::getType).toArray(Class<?>[]::new);
        constructor = canonicalConstructor(type, parameterTypes);
        defaults = Arrays.stream(parameterTypes).map(Defaults::defaultValue).toArray();
    }

    private static <T> Constructor<T> canonicalConstructor(Class<T> type, Class<?>[] parameterTypes) {
        try {
            Constructor<T> constructor = type.getDeclaredConstructor(parameterTypes);
            if (constructor.trySetAccessible()) {
                return constructor;
            }
            throw new IllegalArgumentException(
                    "Cannot access canonical constructor of " + type.getName() + "; open its package to dynamic-grpc"
            );
        } catch (NoSuchMethodException exception) {
            throw new IllegalArgumentException("Missing canonical constructor for " + type.getName(), exception);
        }
    }

    static void validateComponents(MessageMetadata message) {
        Set<String> mapped = new HashSet<>();
        message.getFields().forEach(field -> mapped.add(field.getField().getName()));
        message.unknownFieldTarget().ifPresent(field -> mapped.add(field.getName()));
        for (RecordComponent component : message.getRawType().getRecordComponents()) {
            if (isUnmapped(component, mapped)) {
                throw new IllegalArgumentException(
                        "Unmapped record component " + message.getRawType().getName() + "."
                                + component.getName() + "; specify @ProtoField or supply a matching ProtoSchema"
                );
            }
        }
    }

    private static boolean isUnmapped(RecordComponent component, Set<String> mapped) {
        return !mapped.contains(component.getName());
    }

    Object[] newArguments() {
        return defaults.clone();
    }

    T construct(Object[] arguments) throws InvalidProtocolBufferException {
        try {
            return constructor.newInstance(arguments);
        } catch (InvocationTargetException exception) {
            throw new InvalidProtocolBufferException(
                    "Canonical constructor rejected " + constructor.getDeclaringClass().getName(),
                    exception
            );
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Cannot invoke " + constructor, exception);
        }
    }
}
