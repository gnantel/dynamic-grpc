package com.gerardnantel.grpc.field;

import java.lang.reflect.AnnotatedParameterizedType;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Arrays;

/**
 * Carries scalar encodings through generic type resolution. Java's Type omits type-use annotations, so nested arguments such as
 * {@code Box<@Fixed64 Long>} need their markers before the owning message resolves its type variables.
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
        return Arrays.stream(annotatedType.getAnnotatedActualTypeArguments())
                .map(ScalarAnnotationParameterizedType::annotatedArgument)
                .toArray(Type[]::new);
    }

    private static Type annotatedArgument(AnnotatedType argument) {
        if (argument instanceof AnnotatedParameterizedType nested) {
            ParameterizedType type = (ParameterizedType) nested.getType();
            return new ScalarAnnotationParameterizedType(type.getRawType(), nested);
        }
        return ScalarAnnotationTypeResolver.resolveAnnotatedType(argument, argument.getType());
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
