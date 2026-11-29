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

import java.lang.reflect.AnnotatedParameterizedType;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

/** Resolves annotated generic arguments to scalar wrapper types used during field metadata discovery. */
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
            actualTypeArguments[i] =
                    getScalarAnnotationTypeOrOriginal(annotatedTypeArguments[i], actualTypeArguments[i]);
        }
        return actualTypeArguments;
    }

    private Type getScalarAnnotationTypeOrOriginal(AnnotatedType annotatedTypeArgument, Type originalType) {
        if (ReflectionUtils.hasAnnotation(annotatedTypeArgument, UInt32.class)) {
            return UInt32.class;
        }
        if (ReflectionUtils.hasAnnotation(annotatedTypeArgument, SInt32.class)) {
            return SInt32.class;
        }
        if (ReflectionUtils.hasAnnotation(annotatedTypeArgument, Fixed32.class)) {
            return Fixed32.class;
        }
        if (ReflectionUtils.hasAnnotation(annotatedTypeArgument, SFixed32.class)) {
            return SFixed32.class;
        }
        if (ReflectionUtils.hasAnnotation(annotatedTypeArgument, UInt64.class)) {
            return UInt64.class;
        }
        if (ReflectionUtils.hasAnnotation(annotatedTypeArgument, SInt64.class)) {
            return SInt64.class;
        }
        if (ReflectionUtils.hasAnnotation(annotatedTypeArgument, Fixed64.class)) {
            return Fixed64.class;
        }
        if (ReflectionUtils.hasAnnotation(annotatedTypeArgument, SFixed64.class)) {
            return SFixed64.class;
        }
        return originalType;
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
