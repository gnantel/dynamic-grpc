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
import com.google.common.reflect.TypeToken;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.AnnotatedParameterizedType;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

/**
 * Resolves annotated generic arguments to scalar wrapper types used during field metadata discovery.
 */
final class ScalarAnnotationParameterizedType implements ParameterizedType {
    private final Type rawType;
    private final AnnotatedParameterizedType annotatedType;

    ScalarAnnotationParameterizedType(Type rawType, AnnotatedParameterizedType annotatedType) {
        this.rawType = rawType;
        this.annotatedType = annotatedType;
    }

    @Override
    public Type[] getActualTypeArguments() {
        AnnotatedType[] annotatedTypeArguments = annotatedType.getAnnotatedActualTypeArguments();
        Type[] actualTypeArguments = ((ParameterizedType) annotatedType.getType()).getActualTypeArguments();
        for (int i = 0; i < annotatedTypeArguments.length; ++i) {
            actualTypeArguments[i] = getScalarAnnotationTypeOrOriginal(annotatedTypeArguments[i], actualTypeArguments[i]);
        }
        return actualTypeArguments;
    }

    private Type getScalarAnnotationTypeOrOriginal(AnnotatedType annotatedTypeArgument, Type originalType) {
        Type scalarAnnotationType = getScalarAnnotationType(annotatedTypeArgument);
        return scalarAnnotationType == null ? originalType : scalarAnnotationType;
    }

    static Type getScalarAnnotationType(AnnotatedElement annotatedElement) {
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

    @SuppressWarnings("UnstableApiUsage")
    static TypeToken<?> resolve(
            TypeToken<?> resolutionContext,
            Type rawType,
            AnnotatedParameterizedType annotatedType
    ) {
        return resolutionContext.resolveType(new ScalarAnnotationParameterizedType(rawType, annotatedType));
    }

    static Type getScalarRuntimeType(Type type) {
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

    @Override
    public Type getRawType() {
        return rawType;
    }

    @Override
    public Type getOwnerType() {
        return null;
    }
}
