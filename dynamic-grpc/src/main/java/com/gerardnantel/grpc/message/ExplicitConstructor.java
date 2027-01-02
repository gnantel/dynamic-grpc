package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.ProtoConstructor;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.field.FieldMetadata;
import com.google.common.base.Defaults;
import com.google.common.reflect.TypeToken;
import com.google.protobuf.InvalidProtocolBufferException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Binds the single explicitly selected constructor of an ordinary immutable message class. */
final class ExplicitConstructor<T> {
    private final Constructor<T> constructor;
    private final Object[] defaults;
    private Map<Field, Integer> argumentIndexes = Map.of();

    private ExplicitConstructor(Constructor<T> constructor) {
        this.constructor = constructor;
        defaults = Arrays.stream(constructor.getParameterTypes()).map(Defaults::defaultValue).toArray();
    }

    static Optional<ExplicitConstructor<?>> find(Class<?> messageType) {
        var annotatedConstructors = Arrays.stream(messageType.getDeclaredConstructors())
                .filter(constructor -> constructor.isAnnotationPresent(ProtoConstructor.class))
                .toList();
        if (annotatedConstructors.size() > 1) {
            throw new IllegalArgumentException(
                    messageType.getName() + " declares multiple @ProtoConstructor constructors; only one is allowed"
            );
        }
        if (annotatedConstructors.isEmpty()) {
            return Optional.empty();
        }
        if (messageType.isRecord()) {
            throw new IllegalArgumentException("@ProtoConstructor is not supported on record " + messageType.getName());
        }
        if (Modifier.isAbstract(messageType.getModifiers())) {
            throw new IllegalArgumentException("@ProtoConstructor requires a concrete class, got " + messageType.getName());
        }
        return Optional.of(new ExplicitConstructor<>(annotatedConstructors.get(0)));
    }

    void bind(MessageMetadata message) {
        makeAccessible();
        validateSupportedFields(message);
        argumentIndexes = bindParameters(message);
        validateCompleteCoverage(message, argumentIndexes);
    }

    private void makeAccessible() {
        if (constructor.trySetAccessible()) {
            return;
        }
        throw new IllegalArgumentException(
                "Cannot access @ProtoConstructor of " + constructor.getDeclaringClass().getName()
                        + "; open its package to dynamic-grpc"
        );
    }

    private static void validateSupportedFields(MessageMetadata message) {
        if (message.unknownFieldTarget().isPresent()) {
            throw new IllegalArgumentException(
                    "@ProtoConstructor does not support unknown fields on " + message.getRawType().getName()
            );
        }
        message.getFields().forEach(ExplicitConstructor::validateSupportedField);
    }

    private static void validateSupportedField(FieldMetadata field) {
        if (isCompositeField(field)) {
            throw new IllegalArgumentException(
                    "@ProtoConstructor does not support composite field " + field.getField()
            );
        }
    }

    private static boolean isCompositeField(FieldMetadata field) {
        return field.isRepeated()
                || field.isMap()
                || field.isOneOf()
                || field.isAny();
    }

    private Map<Field, Integer> bindParameters(MessageMetadata message) {
        Map<Field, Integer> argumentIndexes = new HashMap<>();
        Parameter[] parameters = constructor.getParameters();
        for (int index = 0; index < parameters.length; index++) {
            bindParameter(message, parameters[index], index, argumentIndexes);
        }
        return argumentIndexes;
    }

    private void bindParameter(MessageMetadata message, Parameter parameter, int index, Map<Field, Integer> indexes) {
        ProtoField fieldMapping = parameter.getAnnotation(ProtoField.class);
        if (fieldMapping == null) {
            throw new IllegalArgumentException(parameterLocation(index) + " must declare @ProtoField");
        }
        Field field = validatedFieldForParameter(message, parameter, index, fieldMapping.value());
        Integer previousArgumentIndex = indexes.put(field, index);
        if (previousArgumentIndex != null) {
            throw new IllegalArgumentException(
                    parameterLocation(index) + " duplicates the mapping of parameter " + previousArgumentIndex
            );
        }
    }

    private String parameterLocation(int index) {
        return "@ProtoConstructor parameter " + index + " of " + constructor.getDeclaringClass().getName();
    }

    private Field validatedFieldForParameter(MessageMetadata message, Parameter parameter, int index, int fieldNumber) {
        FieldMetadata field = message.fieldForNumber(fieldNumber)
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                parameterLocation(index) + " maps missing protobuf field #" + fieldNumber
                        )
                );
        validateParameterType(message, parameter, index, message.resolveDeclaredFieldType(field));
        return field.getField();
    }

    private static void validateParameterType(
            MessageMetadata message,
            Parameter parameter,
            int index,
            TypeToken<?> expectedType
    ) {
        TypeToken<?> parameterType = TypeToken.of(message.getType()).resolveType(parameter.getParameterizedType());
        if (parameterType.equals(expectedType)) {
            return;
        }
        throw new IllegalArgumentException(
                "Constructor parameter " + index + " has type " + parameterType + " but mapped field has type " + expectedType
        );
    }

    private static void validateCompleteCoverage(MessageMetadata message, Map<Field, Integer> indexes) {
        for (FieldMetadata field : message.getFields()) {
            requireMapped(field.getField(), indexes);
        }
    }

    private static void requireMapped(Field field, Map<Field, Integer> indexes) {
        if (indexes.containsKey(field)) {
            return;
        }
        throw new IllegalArgumentException("@ProtoConstructor has no parameter mapped to " + field);
    }

    int argumentIndex(Field field) {
        Integer index = argumentIndexes.get(field);
        if (index == null) {
            throw new IllegalArgumentException("Constructor has no parameter mapped to " + field);
        }
        return index;
    }

    Object[] newArguments() {
        return defaults.clone();
    }

    T construct(Object[] arguments) throws InvalidProtocolBufferException {
        try {
            return constructor.newInstance(arguments);
        } catch (InvocationTargetException exception) {
            throw new InvalidProtocolBufferException(
                    "Constructor rejected " + constructor.getDeclaringClass().getName(),
                    exception
            );
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Cannot invoke " + constructor, exception);
        }
    }

}
