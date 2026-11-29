package com.gerardnantel.grpc.utils;

import com.google.common.reflect.TypeToken;
import java.lang.reflect.Type;

/** Provides generic-type operations used while discovering mapped messages. */
@SuppressWarnings("UnstableApiUsage")
public class TypeUtils {
    private TypeUtils() {
        // default private constructor for static class
    }

    //    public static Type getType(Type type) {
    //        if (type instanceof AnnotatedParameterizedType) {
    //            return ((AnnotatedParameterizedType) type).getType();
    //        }
    //        return type;
    //    }

    public static Class<?> getRawType(Type type) {
        return TypeToken.of(type)
                .getRawType();
    }

    //    public static Type resolveType(Field field, Type resolvedOwnerType) {
    //        TypeToken.of(getType(resolvedOwnerType)).resolveType(field.getGenericType());
    //        if (resolvedOwnerType instanceof AnnotatedParameterizedType) {
    //        }
    //        TypeToken.of(getType(resolvedType)).resolveType(typeToBeResolved);
    //    }
    //
    //    private static class AnnotatedParameterizedTypeImpl implements AnnotatedParameterizedType, Serializable {
    //        private final AnnotatedParameterizedType annotatedParameterizedType;
    //        private final ParameterizedType parameterizedType;
    //
    //        public AnnotatedParameterizedTypeImpl(AnnotatedParameterizedType annotatedParameterizedType,
    //                                              ParameterizedType parameterizedType) {
    //            this.annotatedParameterizedType = annotatedParameterizedType;
    //            this.parameterizedType = parameterizedType;
    //        }
    //
    //        @Override
    //        public AnnotatedType[] getAnnotatedActualTypeArguments() {
    //            AnnotatedType[] newAnnotatedTypes = new
    // AnnotatedType[annotatedParameterizedType.getAnnotatedActualTypeArguments().length];
    //            for (int i = 0; i < parameterizedType.getActualTypeArguments().length; ++i) {
    //                newAnnotatedTypes[i] = new
    // AnnotatedTypeImpl(annotatedParameterizedType.getAnnotatedActualTypeArguments()[i],
    //                                                             parameterizedType.getActualTypeArguments()[i]);
    //            }
    //            return newAnnotatedTypes;
    //        }
    //
    //        @Override
    //        public Type getType() {
    //            return parameterizedType;
    //        }
    //
    //        @Override
    //        public <T extends Annotation> T getAnnotation(Class<T> aClass) {
    //            return annotatedParameterizedType.getAnnotation(aClass);
    //        }
    //
    //        @Override
    //        public Annotation[] getAnnotations() {
    //            return annotatedParameterizedType.getAnnotations();
    //        }
    //
    //        @Override
    //        public Annotation[] getDeclaredAnnotations() {
    //            return annotatedParameterizedType.getDeclaredAnnotations();
    //        }
    //    }
    //
    //    private static class AnnotatedTypeImpl implements AnnotatedType, Serializable {
    //        private final AnnotatedType annotatedType;
    //        private final Type type;
    //
    //        AnnotatedTypeImpl(AnnotatedType annotatedType, Type type) {
    //            this.annotatedType = annotatedType;
    //            this.type = type;
    //        }
    //
    //        @Override
    //        public Type getType() {
    //            return type;
    //        }
    //
    //        @Override
    //        public <T extends Annotation> T getAnnotation(Class<T> aClass) {
    //            return annotatedType.getAnnotation(aClass);
    //        }
    //
    //        @Override
    //        public Annotation[] getAnnotations() {
    //            return annotatedType.getAnnotations();
    //        }
    //
    //        @Override
    //        public Annotation[] getDeclaredAnnotations() {
    //            return annotatedType.getDeclaredAnnotations();
    //        }
    //    }
}
