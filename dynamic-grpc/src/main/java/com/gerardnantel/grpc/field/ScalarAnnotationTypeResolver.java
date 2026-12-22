package com.gerardnantel.grpc.field;

import com.gerardnantel.grpc.Fixed32;
import com.gerardnantel.grpc.Fixed64;
import com.gerardnantel.grpc.SFixed32;
import com.gerardnantel.grpc.SFixed64;
import com.gerardnantel.grpc.SInt32;
import com.gerardnantel.grpc.SInt64;
import com.gerardnantel.grpc.UInt32;
import com.gerardnantel.grpc.UInt64;
import com.gerardnantel.grpc.utils.ReflectionUtils;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Type;

/**
 * Resolves protobuf scalar annotations to metadata markers and Java runtime types.
 */
final class ScalarAnnotationTypeResolver {
    private ScalarAnnotationTypeResolver() {
    }

    static Type resolveAnnotatedType(AnnotatedElement annotatedElement, Type originalType) {
        Type markerType = markerType(annotatedElement);
        return markerType == null ? originalType : markerType;
    }

    private static Type markerType(AnnotatedElement annotatedElement) {
        if (ReflectionUtils.hasAnnotation(annotatedElement, UInt32.class)) {
            return UInt32.class;
        }
        if (ReflectionUtils.hasAnnotation(annotatedElement, SInt32.class)) {
            return SInt32.class;
        }
        if (ReflectionUtils.hasAnnotation(annotatedElement, Fixed32.class)) {
            return Fixed32.class;
        }
        if (ReflectionUtils.hasAnnotation(annotatedElement, SFixed32.class)) {
            return SFixed32.class;
        }
        if (ReflectionUtils.hasAnnotation(annotatedElement, UInt64.class)) {
            return UInt64.class;
        }
        if (ReflectionUtils.hasAnnotation(annotatedElement, SInt64.class)) {
            return SInt64.class;
        }
        if (ReflectionUtils.hasAnnotation(annotatedElement, Fixed64.class)) {
            return Fixed64.class;
        }
        if (ReflectionUtils.hasAnnotation(annotatedElement, SFixed64.class)) {
            return SFixed64.class;
        }
        return null;
    }

    static boolean hasScalarAnnotation(AnnotatedElement annotatedElement) {
        return markerType(annotatedElement) != null;
    }

    static Type runtimeType(Type type) {
        if (isIntScalarAnnotation(type)) {
            return Integer.class;
        }
        if (isLongScalarAnnotation(type)) {
            return Long.class;
        }
        return type;
    }

    private static boolean isIntScalarAnnotation(Type type) {
        return type == UInt32.class || type == SInt32.class || type == Fixed32.class || type == SFixed32.class;
    }

    private static boolean isLongScalarAnnotation(Type type) {
        return type == UInt64.class || type == SInt64.class || type == Fixed64.class || type == SFixed64.class;
    }
}
