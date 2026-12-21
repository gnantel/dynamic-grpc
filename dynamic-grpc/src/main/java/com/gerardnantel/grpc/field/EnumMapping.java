package com.gerardnantel.grpc.field;

import com.gerardnantel.grpc.ProtoEnumName;
import com.google.protobuf.Descriptors.EnumDescriptor;
import com.google.protobuf.Descriptors.EnumValueDescriptor;
import com.google.protobuf.InvalidProtocolBufferException;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Maps Java enum constants to protobuf descriptor numbers.
 */
final class EnumMapping {
    private final String protobufEnumFullName;
    private final Enum<?> defaultJavaValue;
    private final Map<Enum<?>, Integer> numbersByJavaValue;
    private final Map<Integer, Enum<?>> javaValuesByNumber;

    private EnumMapping(
            String protobufEnumFullName,
            Enum<?> defaultJavaValue,
            Map<Enum<?>, Integer> numbersByJavaValue,
            Map<Integer, Enum<?>> javaValuesByNumber
    ) {
        this.protobufEnumFullName = protobufEnumFullName;
        this.defaultJavaValue = defaultJavaValue;
        this.numbersByJavaValue = numbersByJavaValue;
        this.javaValuesByNumber = javaValuesByNumber;
    }

    static EnumMapping create(Class<?> javaEnumType, EnumDescriptor protobufEnum) {
        Map<Enum<?>, Integer> numbersByJavaValue = new LinkedHashMap<>();
        Map<Integer, Enum<?>> javaValuesByNumber = new LinkedHashMap<>();
        for (Object constant : javaEnumType.getEnumConstants()) {
            addJavaValue((Enum<?>) constant, javaEnumType, protobufEnum, numbersByJavaValue, javaValuesByNumber);
        }
        int defaultNumber = protobufEnum.getValues().get(0).getNumber();
        return new EnumMapping(
                protobufEnum.getFullName(),
                javaValuesByNumber.get(defaultNumber),
                numbersByJavaValue,
                javaValuesByNumber
        );
    }

    private static void addJavaValue(
            Enum<?> javaValue,
            Class<?> javaEnumType,
            EnumDescriptor protobufEnum,
            Map<Enum<?>, Integer> numbersByJavaValue,
            Map<Integer, Enum<?>> javaValuesByNumber
    ) {
        String protobufName = protobufName(javaValue, javaEnumType);
        EnumValueDescriptor protobufValue = protobufEnum.findValueByName(protobufName);
        if (protobufValue == null) {
            throw new IllegalArgumentException(
                    "Java enum " + javaEnumType.getName() + " constant " + javaValue.name()
                            + " maps to missing protobuf enum value " + protobufEnum.getFullName() + "." + protobufName
            );
        }
        numbersByJavaValue.put(javaValue, protobufValue.getNumber());
        javaValuesByNumber.putIfAbsent(protobufValue.getNumber(), javaValue);
    }

    private static String protobufName(Enum<?> javaValue, Class<?> javaEnumType) {
        try {
            Field constantField = javaEnumType.getField(javaValue.name());
            ProtoEnumName annotation = constantField.getAnnotation(ProtoEnumName.class);
            return annotation == null ? javaValue.name() : requireNonBlankName(annotation.value(), javaEnumType, javaValue);
        } catch (NoSuchFieldException exception) {
            throw new IllegalStateException("Java enum constant field is unavailable for " + javaValue, exception);
        }
    }

    private static String requireNonBlankName(String name, Class<?> javaEnumType, Enum<?> javaValue) {
        if (!name.isBlank()) {
            return name;
        }
        throw new IllegalArgumentException(
                "Java enum " + javaEnumType.getName() + " constant " + javaValue.name()
                        + " has a blank @ProtoEnumName value"
        );
    }

    int numberFor(Enum<?> javaValue) {
        Integer number = numbersByJavaValue.get(javaValue);
        if (number == null) {
            throw new IllegalArgumentException(
                    "Java enum value " + javaValue + " is not mapped to protobuf enum " + protobufEnumFullName
            );
        }
        return number;
    }

    Object javaValueFor(int number) throws InvalidProtocolBufferException {
        Enum<?> javaValue = javaValuesByNumber.get(number);
        if (javaValue == null) {
            throw new InvalidProtocolBufferException(
                    "Unknown numeric value " + number + " for protobuf enum " + protobufEnumFullName
            );
        }
        return javaValue;
    }

    Object defaultJavaValue() {
        return defaultJavaValue;
    }

    boolean isEquivalentTo(EnumMapping other) {
        return numbersByJavaValue.equals(other.numbersByJavaValue)
                && Objects.equals(defaultJavaValue, other.defaultJavaValue);
    }

    String describe() {
        String mappings = numbersByJavaValue
                .entrySet()
                .stream()
                .map(entry -> entry.getKey().name() + "=" + entry.getValue())
                .collect(Collectors.joining(", "));
        String defaultValue = defaultJavaValue == null ? "none" : defaultJavaValue.name();
        return protobufEnumFullName + " {" + mappings + "; default=" + defaultValue + "}";
    }
}
