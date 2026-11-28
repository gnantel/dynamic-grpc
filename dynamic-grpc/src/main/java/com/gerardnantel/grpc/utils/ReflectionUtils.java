package com.gerardnantel.grpc.utils;

import java.lang.annotation.Annotation;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

public class ReflectionUtils {
    public static <U extends Annotation> Map<Field, U> getDeclaredFieldsWithAnnotation(Class<?> type,
                                                                                       Class<U> annotationType) {
        Map<Field, U> fieldAnnotations = getDeclaredElementsWithAnnotation(type.getDeclaredFields(), annotationType);
        makeAccessible(fieldAnnotations.keySet());
        return fieldAnnotations;
    }

    public static <U extends Annotation> Map<Method, U> getDeclaredMethodsWithAnnotation(Class<?> type,
                                                                                         Class<U> annotationType) {
        Map<Method, U> methodAnnotations = getDeclaredElementsWithAnnotation(type.getDeclaredMethods(), annotationType);
        makeAccessible(methodAnnotations.keySet());
        return methodAnnotations;
    }

    public static boolean anyAssignableFrom(Class<?> otherClass, Class<?>... assignableFromClasses) {
        for (Class<?> assignableFromClass : assignableFromClasses) {
            if (assignableFromClass.isAssignableFrom(otherClass)) {
                return true;
            }
        }

        return false;
    }

    private static <T extends AnnotatedElement, U extends Annotation> Map<T, U> getDeclaredElementsWithAnnotation(
            T[] elements,
            Class<U> annotationType) {
        Map<T, U> elementsWithAnnotation = new HashMap<>();
        for (T element : elements) {
            if (element.isAnnotationPresent(annotationType)) {
                elementsWithAnnotation.put(element, element.getAnnotation(annotationType));
            }
        }
        return elementsWithAnnotation;
    }

    private static <C extends Iterable<T>, T extends AccessibleObject> C makeAccessible(C objects) {
        for (T object : objects) {
            if (!object.isAccessible()) {
                object.setAccessible(true);
            }
        }
        return objects;
    }

    //    public static <T extends Annotation> boolean hasAnnotation(Field field,
//                                                               Class<T> annotationClass) {
//        if (ReflectionUtils.hasAnnotation((AnnotatedElement)field, annotationClass)) {
//            return true;
//        }
//
//        Type genericType = field.getAnnotatedType();
////        return annotation != null;
//    }
    public static <T extends Annotation> boolean hasAnnotation(AnnotatedElement annotatedElement,
                                                               Class<T> annotationClass) {
        Annotation annotation = annotatedElement.getAnnotation(annotationClass);
        return annotation != null;
    }

    @SuppressWarnings("unchecked")
    public static <MessageType, FieldType> FieldType getField(MessageType message, Field field) {
        try {
            return (FieldType) field.get(message);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
