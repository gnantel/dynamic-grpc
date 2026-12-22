package com.gerardnantel.grpc.field;

import com.google.common.reflect.TypeToken;
import java.lang.reflect.AnnotatedParameterizedType;
import java.lang.reflect.Type;

/**
 * Resolves an annotated parameterized type against a generic type context.
 */
@SuppressWarnings("UnstableApiUsage")
final class ParameterizedTypeResolver {
    private ParameterizedTypeResolver() {
    }

    static TypeToken<?> resolveScalarAnnotatedType(
            TypeToken<?> resolutionContext,
            Type rawType,
            AnnotatedParameterizedType annotatedType
    ) {
        return resolutionContext.resolveType(new ScalarAnnotationParameterizedType(rawType, annotatedType));
    }
}
