package com.gerardnantel.grpc.field;

import com.google.common.reflect.TypeToken;
import java.lang.reflect.AnnotatedArrayType;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Field;

/**
 * Resolves declared and annotated Java array element types against a message's generic type.
 */
@SuppressWarnings("UnstableApiUsage")
final class ArrayElementTypeResolver {
    private ArrayElementTypeResolver() {
    }

    static TypeToken<?> resolve(Field field, TypeToken<?> resolvedArrayType, TypeToken<?> owner) {
        return ParameterizedTypeResolver.resolveTypeWithScalarAnnotations(
                owner,
                annotatedElementType(field),
                resolvedArrayType.getComponentType()
        );
    }

    static AnnotatedType annotatedElementType(Field field) {
        AnnotatedType annotatedFieldType = field.getAnnotatedType();
        if (!(annotatedFieldType instanceof AnnotatedArrayType)) {
            return null;
        }
        return ((AnnotatedArrayType) annotatedFieldType).getAnnotatedGenericComponentType();
    }
}
