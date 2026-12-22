package com.gerardnantel.grpc.field;

import com.google.common.reflect.TypeToken;
import java.lang.reflect.AnnotatedArrayType;
import java.lang.reflect.AnnotatedParameterizedType;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Field;
import java.lang.reflect.Type;

/**
 * Resolves declared and annotated Java array element types against a message's generic type.
 */
@SuppressWarnings("UnstableApiUsage")
final class ArrayElementTypeResolver {
    private ArrayElementTypeResolver() {
    }

    static TypeToken<?> resolve(Field field, TypeToken<?> resolvedArrayType, Type parentMessageType) {
        TypeToken<?> resolvedElementType = resolvedArrayType.getComponentType();
        AnnotatedType annotatedElementType = annotatedElementType(field);
        if (!(annotatedElementType instanceof AnnotatedParameterizedType)) {
            return resolvedElementType;
        }
        return ParameterizedTypeResolver.resolveScalarAnnotatedType(
                TypeToken.of(parentMessageType),
                resolvedElementType.getRawType(),
                (AnnotatedParameterizedType) annotatedElementType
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
