package com.gerardnantel.grpc.field;

import java.lang.reflect.Type;
import java.util.Collection;
import java.util.Map;

/**
 * Defines equality and nesting constraints for repeated Java element types.
 */
public final class RepeatedElementPolicy {
    private RepeatedElementPolicy() {
    }

    public static void validateParserElementNesting(FieldMetadata field) {
        if (!isUnsupportedNestedElement(field)) {
            return;
        }
        throw new IllegalArgumentException(
                RepeatedCollectionStorage.javaField(field.getField())
                        + " " + nestedElementMessage(field.getEffectiveResolvedType())
        );
    }

    public static boolean isUnsupportedNestedElement(FieldMetadata field) {
        return field.isRepeated() && isNestedElementType(field.getEffectiveRawType());
    }

    public static boolean isUnsupportedNestedSetElement(FieldMetadata field) {
        Class<?> declaredType = field.getField().getType();
        return RepeatedCollectionStorage.isRepeatedCollection(declaredType)
                && RepeatedCollectionStorage.forDeclaredType(declaredType) == RepeatedCollectionStorage.SET
                && isUnsupportedNestedElement(field);
    }

    public static boolean isNestedElementType(Class<?> elementType) {
        return Collection.class.isAssignableFrom(elementType)
                || Map.class.isAssignableFrom(elementType)
                || FieldMetadata.isRepeatedArrayType(elementType);
    }

    public static String nestedElementMessage(Type elementType) {
        return "has unsupported repeated element type "
                + elementType.getTypeName() + "; repeated field elements cannot be collection-valued or nested arrays";
    }
}
