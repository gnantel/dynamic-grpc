package com.gerardnantel.grpc.field;

import com.google.common.reflect.TypeToken;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Checks whether a Java field can receive repeated protobuf values. The resolved declaration matters because a generic field erased to Set
 * may actually require a SortedSet, which cannot hold a LinkedHashSet.
 *
 * These rules do not require descriptors. Schema validation collects the problems alongside wire-type mismatches; without a schema, the
 * first problem stops binding before any parsers are registered.
 */
@SuppressWarnings("UnstableApiUsage")
public final class RepeatedFieldValidator {
    private RepeatedFieldValidator() {
    }

    static void requireElementType(Field field, TypeToken<?> resolvedFieldType) {
        if (resolvedFieldType.getType() instanceof ParameterizedType) {
            return;
        }
        validateAssignment(resolvedFieldType, failOnMismatch(field));
        throw invalidField(
                field,
                "declares raw repeated Java type " + resolvedFieldType.getType().getTypeName()
                        + " whose element type cannot be determined; declare a parameterized "
                        + collectionInterface(resolvedFieldType.getRawType()).getName() + "<T> type"
        );
    }

    private static void validateAssignment(TypeToken<?> resolvedFieldType, Consumer<String> report) {
        Class<?> declaredType = resolvedFieldType.getRawType();
        Class<?> collectionType = collectionInterface(declaredType);
        Class<?> implementation = CollectionImplementation.forFieldType(declaredType).implementationClass();
        if (!declaredType.isAssignableFrom(implementation)) {
            report.accept(
                    "declares repeated Java type " + resolvedFieldType.getType().getTypeName()
                            + " which cannot accept parser-created " + implementation.getName()
                            + "; declare a compatible " + collectionType.getName() + " type"
            );
        }
    }

    private static Class<?> collectionInterface(Class<?> type) {
        return Set.class.isAssignableFrom(type) ? Set.class : List.class;
    }

    private static Consumer<String> failOnMismatch(Field field) {
        return detail -> {
            throw invalidField(field, detail);
        };
    }

    private static IllegalArgumentException invalidField(Field field, String detail) {
        return new IllegalArgumentException("Java field " + field.getDeclaringClass().getName() + "." + field.getName() + " " + detail);
    }

    public static void validateWithoutSchema(FieldMetadata field, TypeToken<?> resolvedFieldType) {
        if (field.isRepeated() || FieldMetadata.isRepeatedCollectionType(resolvedFieldType.getRawType())) {
            validate(field, resolvedFieldType, failOnMismatch(field.getField()));
        }
    }

    public static void validate(FieldMetadata field, TypeToken<?> resolvedFieldType, Consumer<String> report) {
        if (!field.isRepeated()) {
            report.accept(singularCollectionMessage(resolvedFieldType.getType()));
            return;
        }
        if (!field.isRepeatedArray()) {
            validateAssignment(resolvedFieldType, report);
        }
        validateElement(field, report);
    }

    private static String singularCollectionMessage(Type resolvedType) {
        return "resolves to Java collection type " + resolvedType.getTypeName()
                + " but field metadata is singular; repeated fields require a declared java.util.List or java.util.Set"
                + " and maps require a declared java.util.Map";
    }

    private static void validateElement(FieldMetadata field, Consumer<String> report) {
        if (field.hasNestedRepeatedElement()) {
            report.accept(
                    "has unsupported repeated element type " + field.getEffectiveResolvedType().getTypeName()
                            + "; repeated field elements cannot be collection-valued or nested arrays"
            );
        }
        if (isByteArraySet(field)) {
            report.accept(
                    "has unsupported repeated Set element type byte[]; Set<byte[]> cannot collapse equal protobuf bytes values"
                            + " because Java arrays use identity equality; use java.util.List<byte[]> or byte[][]"
            );
        }
    }

    private static boolean isByteArraySet(FieldMetadata field) {
        return Set.class.isAssignableFrom(field.getField().getType()) && field.getEffectiveRawType() == byte[].class;
    }
}
