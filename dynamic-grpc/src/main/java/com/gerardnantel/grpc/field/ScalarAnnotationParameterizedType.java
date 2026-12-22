package com.gerardnantel.grpc.field;

import java.lang.reflect.AnnotatedParameterizedType;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

/** Implements a parameterized type whose annotated arguments use scalar metadata markers. */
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
            actualTypeArguments[i] = ScalarAnnotationTypeResolver.resolveAnnotatedType(annotatedTypeArguments[i], actualTypeArguments[i]);
        }
        return actualTypeArguments;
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
