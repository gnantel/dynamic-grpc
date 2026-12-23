package com.gerardnantel.grpc.field;

import com.google.common.reflect.TypeToken;
import java.lang.reflect.AnnotatedParameterizedType;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Type;

/**
 * Resolves scalar annotations in the context of the declaring message. A component such as {@code Box<T>} does not itself know what the
 * enclosing message supplied for {@code T}.
 */
@SuppressWarnings("UnstableApiUsage")
final class ParameterizedTypeResolver {
    private ParameterizedTypeResolver() {
    }

    static TypeToken<?> resolveTypeWithScalarAnnotations(TypeToken<?> owner, AnnotatedType declaration, TypeToken<?> resolvedType) {
        if (declaration instanceof AnnotatedParameterizedType parameterized) {
            return resolveAs(owner, resolvedType.getRawType(), parameterized);
        }
        return resolvedType;
    }

    static TypeToken<?> resolveAs(
            TypeToken<?> owner,
            Type rawType,
            AnnotatedParameterizedType annotatedType
    ) {
        return owner.resolveType(new ScalarAnnotationParameterizedType(rawType, annotatedType));
    }
}
