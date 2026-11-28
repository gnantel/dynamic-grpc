package com.gerardnantel.grpc.field;

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.AnnotatedParameterizedType;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.common.reflect.TypeToken;
import org.apache.commons.lang3.StringUtils;

import com.gerardnantel.grpc.Any;
import com.gerardnantel.grpc.Fixed32;
import com.gerardnantel.grpc.Fixed64;
import com.gerardnantel.grpc.OneOf;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.SFixed32;
import com.gerardnantel.grpc.SFixed64;
import com.gerardnantel.grpc.SInt32;
import com.gerardnantel.grpc.SInt64;
import com.gerardnantel.grpc.UInt32;
import com.gerardnantel.grpc.UInt64;
import com.gerardnantel.grpc.message.MessageMetadata;
import com.gerardnantel.grpc.utils.ReflectionUtils;

// TODO: Support arrays, sets, or collections in general

/**
 * Factory for {@link FieldMetadata} instances.
 *
 * Some complex rules are used to handle field metadata and will be detailed in external documentation.
 */
@SuppressWarnings("UnstableApiUsage")
public class FieldMetadataFactory {
    @SuppressWarnings("SpellCheckingInspection")
    private static final String TYPE_URL_PREFIX = "type.googleapis.com/";

    public FieldMetadata create(Field field, ProtoField annotation, MessageMetadata parentMessage) {
        TypeToken resolvedType = resolveType(field, parentMessage.getType());

        ProtoBufType protoBufType = getFieldProtoBufType(field, resolvedType.getRawType());

        resolvedType = adjustResolvedTypeForSpecializedTypes(resolvedType);

        Class<?> rawType = resolvedType.getRawType();
        String typeUrl = determineTypeUrl(field, rawType);
        String oneOfName = getOneOfName(field, rawType);

        return new FieldMetadata(field, rawType, resolvedType.getType(), protoBufType, annotation.value(), typeUrl, oneOfName);
    }

    private TypeToken resolveType(Field field, Type parentMessageType) {
        TypeToken resolvedType = TypeToken.of(parentMessageType).resolveType(field.getGenericType());

        Class<?> rawType = resolvedType.getRawType();
        if (List.class.isAssignableFrom(rawType)) {
            return getResolvedCollectionElementType(resolvedType.getType());
        } else if (Set.class.isAssignableFrom(rawType)) {
            return getResolvedCollectionElementType(resolvedType.getType());
        } else if (resolvedType.getType() instanceof ParameterizedType) {
            return getResolvedParameterizedType(field, resolvedType);
        }
        return resolvedType;
    }

    private static TypeToken<?> getResolvedParameterizedType(Field field, TypeToken resolvedType) {
        Type rawType = resolvedType.getRawType();
        if (Map.class.isAssignableFrom(field.getType())) {
            rawType = MapEntry.class;
        }
        ParameterizedType fakeParameterizedType = new FakeParameterizedType(rawType, (AnnotatedParameterizedType) field.getAnnotatedType());
        return resolvedType.resolveType(fakeParameterizedType);
    }

    private static TypeToken getResolvedCollectionElementType(Type resolvedType) {
        return TypeToken.of(((ParameterizedType) resolvedType).getActualTypeArguments()[0]);
    }

    private static ProtoBufType getFieldProtoBufType(Field field, Class<?> fieldClass) {
        if (List.class.isAssignableFrom(field.getType())) {
            AnnotatedType[] annotatedTypes = getAnnotatedActualTypeArguments(field);
            AnnotatedType annotatedType = annotatedTypes[0];
            return getFieldProtoBufType(annotatedType, fieldClass);
        }
        return getFieldProtoBufType((AnnotatedElement) field, fieldClass);
    }

    private static AnnotatedType[] getAnnotatedActualTypeArguments(Field field) {
        // NOTE: The field that produced the message can never be null when this is called
        AnnotatedParameterizedType annotatedParameterizedType = (AnnotatedParameterizedType) field.getAnnotatedType();
        return annotatedParameterizedType.getAnnotatedActualTypeArguments();
    }

    private static ProtoBufType getFieldProtoBufType(AnnotatedElement annotatedElement, Class<?> fieldClass) {
        if (ReflectionUtils.hasAnnotation(annotatedElement, UInt32.class)) {
            return ensureIsIntField(ProtoBufType.UInt32, fieldClass);
        }
        if (ReflectionUtils.hasAnnotation(annotatedElement, SInt32.class)) {
            return ensureIsIntField(ProtoBufType.SInt32, fieldClass);
        }
        if (ReflectionUtils.hasAnnotation(annotatedElement, UInt64.class)) {
            return ensureIsLongField(ProtoBufType.UInt64, fieldClass);
        }
        if (ReflectionUtils.hasAnnotation(annotatedElement, SInt64.class)) {
            return ensureIsLongField(ProtoBufType.SInt64, fieldClass);
        }
        if (ReflectionUtils.hasAnnotation(annotatedElement, Fixed32.class)) {
            return ensureIsIntField(ProtoBufType.Fixed32, fieldClass);
        }
        if (ReflectionUtils.hasAnnotation(annotatedElement, SFixed32.class)) {
            return ensureIsIntField(ProtoBufType.SFixed32, fieldClass);
        }
        if (ReflectionUtils.hasAnnotation(annotatedElement, Fixed64.class)) {
            return ensureIsLongField(ProtoBufType.Fixed64, fieldClass);
        }
        if (ReflectionUtils.hasAnnotation(annotatedElement, SFixed64.class)) {
            return ensureIsLongField(ProtoBufType.SFixed64, fieldClass);
        }
        return inferFieldProtoBufType(fieldClass);
//        if (isInvalidFieldType(typeFromAnnotation, fieldClass)) {
//            throw new IllegalArgumentException("Field with class " + fieldClass + " cannot be associated with proto field type " + typeFromAnnotation);
//        }
//        return typeFromAnnotation;
    }

    private static ProtoBufType ensureIsIntField(ProtoBufType type, Class<?> fieldType) {
        validateFieldType(type, fieldType, Integer.class, int.class);
        return type;
    }

    private static ProtoBufType ensureIsLongField(ProtoBufType type, Class<?> fieldType) {
        validateFieldType(type, fieldType, Long.class, long.class);
        return type;
    }

    private static void validateFieldType(ProtoBufType type, Class<?> fieldType, Class<?>... validTypes) {
        if (!ReflectionUtils.anyAssignableFrom(fieldType, validTypes)) {
            throw new IllegalArgumentException("Field of type " + fieldType + " cannot be annotated with " + type);
        }
    }

    private static ProtoBufType inferFieldProtoBufType(Class<?> fieldClass) {
        if (ReflectionUtils.anyAssignableFrom(fieldClass, Integer.class, int.class)) {
            return ProtoBufType.Int32;
        }
        if (ReflectionUtils.anyAssignableFrom(fieldClass, Long.class, long.class)) {
            return ProtoBufType.Int64;
        }
        if (ReflectionUtils.anyAssignableFrom(fieldClass, Float.class, float.class)) {
            return ProtoBufType.Float;
        }
        if (ReflectionUtils.anyAssignableFrom(fieldClass, Double.class, double.class)) {
            return ProtoBufType.Double;
        }
        if (String.class.isAssignableFrom(fieldClass)) {
            return ProtoBufType.String;
        }
        if (ReflectionUtils.anyAssignableFrom(fieldClass, Boolean.class, boolean.class)) {
            return ProtoBufType.Bool;
        }
        if (Enum.class.isAssignableFrom(fieldClass)) {
            return ProtoBufType.Enum;
        }
        if (byte[].class.isAssignableFrom(fieldClass)) {
            return ProtoBufType.Bytes;
        }
        if (Map.class.isAssignableFrom(fieldClass)) {
            return ProtoBufType.Message;
        }
        if (UInt32.class.isAssignableFrom(fieldClass)) {
            return ProtoBufType.UInt32;
        }
        if (SInt32.class.isAssignableFrom(fieldClass)) {
            return ProtoBufType.SInt32;
        }
        if (Fixed32.class.isAssignableFrom(fieldClass)) {
            return ProtoBufType.Fixed32;
        }
        if (SFixed32.class.isAssignableFrom(fieldClass)) {
            return ProtoBufType.SFixed32;
        }
        if (UInt64.class.isAssignableFrom(fieldClass)) {
            return ProtoBufType.UInt64;
        }
        if (SInt64.class.isAssignableFrom(fieldClass)) {
            return ProtoBufType.SInt64;
        }
        if (Fixed64.class.isAssignableFrom(fieldClass)) {
            return ProtoBufType.Fixed64;
        }
        if (SFixed64.class.isAssignableFrom(fieldClass)) {
            return ProtoBufType.SFixed64;
        }
        return ProtoBufType.Message;
    }

    private TypeToken adjustResolvedTypeForSpecializedTypes(TypeToken resolvedType) {
        Class<?> rawType = resolvedType.getRawType();
        if (rawType == Fixed64.class) {
            return TypeToken.of(Long.class);
        }
        return resolvedType;
    }
//    private static boolean isInvalidFieldType(ProtoBufType protoBufType, Class<?> fieldClass) {
//        return !isValidFieldType(protoBufType, fieldClass);
//    }
//
//    private static boolean isValidFieldType(ProtoBufType protoBufType, Class<?> fieldClass) {
//        switch (protoBufType) {
//            case Int32:
//            case SInt32:
//            case UInt32:
//            case Fixed32:
//            case SFixed32:
//                return ReflectionUtils.anyAssignableFrom(fieldClass, Integer.class, int.class);
//            case Int64:
//            case SInt64:
//            case UInt64:
//            case Fixed64:
//            case SFixed64:
//                return ReflectionUtils.anyAssignableFrom(fieldClass, Long.class, long.class);
//            case Float:
//                return ReflectionUtils.anyAssignableFrom(fieldClass, Float.class, float.class);
//            case Double:
//                return ReflectionUtils.anyAssignableFrom(fieldClass, Double.class, double.class);
//            case Bool:
//                return ReflectionUtils.anyAssignableFrom(fieldClass, Boolean.class, boolean.class);
//            case Enum:
//                return Enum.class.isAssignableFrom(fieldClass);
//            case String:
//                return String.class.isAssignableFrom(fieldClass);
//            case Bytes:
//                return byte[].class.isAssignableFrom(fieldClass);
//            default:
//                return true;
//        }

    private String determineTypeUrl(Field field, Class<?> rawType) {
        Any anyAnnotation = field.getAnnotation(Any.class);
        if (anyAnnotation == null) {
            return null;
        }

        return determineTypeUrl(rawType);
    }

    private String determineTypeUrl(Class<?> rawType) {
        ProtoMessage messageAnnotation = rawType.getAnnotation(ProtoMessage.class);
        if ((messageAnnotation != null) && StringUtils.isNotEmpty(messageAnnotation.url())) {
            return ensureHasTypeUrlPrefix(messageAnnotation.url());
        }
        return inferTypeUrl(rawType);
    }

    private String ensureHasTypeUrlPrefix(String typeUrl) {
        if (typeUrl.startsWith(TYPE_URL_PREFIX)) {
            return typeUrl;
        }
        return TYPE_URL_PREFIX + typeUrl;
    }

    private String inferTypeUrl(Class<?> rawType) {
        return TYPE_URL_PREFIX + rawType.getName();
    }

    private String getOneOfName(Field field, Class<?> rawType) {
        OneOf oneOfAnnotation = field.getAnnotation(OneOf.class);
        if (oneOfAnnotation != null) {
            String oneOfName = oneOfAnnotation.name();
            if (StringUtils.isBlank(oneOfName)) {
                throw new IllegalArgumentException("@OneOf annotation must contain a non-blank name");
            }
            if (rawType.isPrimitive()) {
                throw new IllegalArgumentException("Only non-primitive typed fields can be annotated with @OneOf");
            }
            return oneOfName;
        }
        return null;
    }

    // NOTE: Does not need to implement serializable since it will be resolved and Types.newParameterizedType() will
    // be called to produce the final parameterized type.
    private static class FakeParameterizedType implements ParameterizedType {
        private final Type rawType;
        private final AnnotatedParameterizedType annotatedType;

        FakeParameterizedType(Type rawType, AnnotatedParameterizedType annotatedType) {
            this.rawType = rawType;
            this.annotatedType = annotatedType;
        }

        @Override
        public Type[] getActualTypeArguments() {
            AnnotatedType[] annotatedTypeArguments = annotatedType.getAnnotatedActualTypeArguments();
            Type[] actualTypeArguments = ((ParameterizedType) annotatedType.getType()).getActualTypeArguments();
            for (int i = 0; i < annotatedTypeArguments.length; ++i) {
                actualTypeArguments[i] = replaceAmbiguousTypeWithSpecializedTypeIfNecessary(annotatedTypeArguments[i], actualTypeArguments[i]);
            }
            return actualTypeArguments;
        }

        private Type replaceAmbiguousTypeWithSpecializedTypeIfNecessary(AnnotatedType type, Type originalType) {
            if (ReflectionUtils.hasAnnotation(type, UInt32.class)) {
                return UInt32.class;
            }
            if (ReflectionUtils.hasAnnotation(type, SInt32.class)) {
                return SInt32.class;
            }
            if (ReflectionUtils.hasAnnotation(type, Fixed32.class)) {
                return Fixed32.class;
            }
            if (ReflectionUtils.hasAnnotation(type, SFixed32.class)) {
                return SFixed32.class;
            }
            if (ReflectionUtils.hasAnnotation(type, UInt64.class)) {
                return UInt64.class;
            }
            if (ReflectionUtils.hasAnnotation(type, SInt64.class)) {
                return SInt64.class;
            }
            if (ReflectionUtils.hasAnnotation(type, Fixed64.class)) {
                return Fixed64.class;
            }
            if (ReflectionUtils.hasAnnotation(type, SFixed64.class)) {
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
}
