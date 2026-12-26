package com.gerardnantel.grpc.field;

import com.gerardnantel.grpc.Any;
import com.gerardnantel.grpc.Fixed32;
import com.gerardnantel.grpc.Fixed64;
import com.gerardnantel.grpc.OneOf;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.SFixed32;
import com.gerardnantel.grpc.SFixed64;
import com.gerardnantel.grpc.SInt32;
import com.gerardnantel.grpc.SInt64;
import com.gerardnantel.grpc.UInt32;
import com.gerardnantel.grpc.UInt64;
import com.gerardnantel.grpc.message.MessageMetadata;
import com.gerardnantel.grpc.utils.ReflectionUtils;
import com.google.common.reflect.TypeToken;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.AnnotatedParameterizedType;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.reflect.TypeUtils;

/**
 * Derives protobuf field metadata from reflected Java fields and mapping annotations.
 */
@SuppressWarnings("UnstableApiUsage")
public class FieldMetadataFactory {
    @SuppressWarnings("SpellCheckingInspection")
    private static final String TYPE_URL_PREFIX = "type.googleapis.com/";

    public FieldMetadata create(Field field, int fieldNumber, MessageMetadata parentMessage) {
        TypeToken resolvedType = resolveType(field, parentMessage.getType());

        ProtoBufType protoBufType = getFieldProtoBufType(field, resolvedType.getRawType());

        resolvedType = adjustResolvedTypeForSpecializedTypes(resolvedType);

        Class<?> rawType = resolvedType.getRawType();
        String typeUrl = determineTypeUrl(field, rawType);
        String oneOfName = getOneOfName(field, rawType);

        return new FieldMetadata(field, rawType, resolvedType.getType(), protoBufType, fieldNumber, typeUrl, oneOfName);
    }

    private static TypeToken<?> resolveType(Field field, Type parentMessageType) {
        TypeToken<?> owner = TypeToken.of(parentMessageType);
        TypeToken<?> resolvedType = owner.resolveType(field.getGenericType());

        if (FieldMetadata.isRepeatedCollectionType(resolvedType.getRawType())) {
            return resolveCollectionElement(field, owner, resolvedType);
        }
        if (FieldMetadata.isRepeatedArrayType(field.getType())) {
            return ArrayElementTypeResolver.resolve(field, resolvedType, owner);
        }
        if (Map.class.isAssignableFrom(field.getType())) {
            return resolveMapEntry(field, owner, resolvedType);
        }
        return ParameterizedTypeResolver.resolveTypeWithScalarAnnotations(owner, field.getAnnotatedType(), resolvedType);
    }

    private static TypeToken<?> resolveCollectionElement(Field field, TypeToken<?> owner, TypeToken<?> collectionType) {
        RepeatedFieldValidator.requireElementType(field, collectionType);
        Type elementType = ((ParameterizedType) collectionType.getType()).getActualTypeArguments()[0];
        return ParameterizedTypeResolver
                .resolveTypeWithScalarAnnotations(owner, annotatedCollectionElementType(field), TypeToken.of(elementType));
    }

    private static AnnotatedType annotatedCollectionElementType(Field field) {
        if (field.getAnnotatedType() instanceof AnnotatedParameterizedType collection) {
            return collection.getAnnotatedActualTypeArguments()[0];
        }
        return null;
    }

    private static TypeToken<?> resolveMapEntry(Field field, TypeToken<?> owner, TypeToken<?> resolvedMapType) {
        if (field.getAnnotatedType() instanceof AnnotatedParameterizedType mapType) {
            return ParameterizedTypeResolver.resolveAs(owner, MapEntry.class, mapType);
        }
        if (resolvedMapType.getType() instanceof ParameterizedType) {
            return resolveParameterizedMapEntry(resolvedMapType);
        }
        throw new IllegalArgumentException("Expected a parameterized map field: " + field);
    }

    private static TypeToken<?> resolveParameterizedMapEntry(TypeToken<?> resolvedMapType) {
        Type[] arguments = Map.class.getTypeParameters();
        Type key = resolvedMapType.resolveType(arguments[0]).getType();
        Type value = resolvedMapType.resolveType(arguments[1]).getType();
        return TypeToken.of(TypeUtils.parameterize(MapEntry.class, key, value));
    }

    private static ProtoBufType getFieldProtoBufType(Field field, Class<?> fieldClass) {
        if (FieldMetadata.isRepeatedCollectionType(field.getType())) {
            return getRepeatedCollectionElementProtoBufType(field, fieldClass);
        }
        if (FieldMetadata.isRepeatedArrayType(field.getType())) {
            return getArrayElementProtoBufType(field, fieldClass);
        }
        return getFieldProtoBufType((AnnotatedElement) field, fieldClass);
    }

    private static ProtoBufType getRepeatedCollectionElementProtoBufType(Field field, Class<?> fieldClass) {
        AnnotatedType annotatedElementType = annotatedCollectionElementType(field);
        if (annotatedElementType != null) {
            return getFieldProtoBufType(annotatedElementType, fieldClass);
        }
        return getFieldProtoBufType((AnnotatedElement) field, fieldClass);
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
    }

    private static ProtoBufType ensureIsIntField(ProtoBufType type, Class<?> fieldType) {
        validateFieldType(type, fieldType, Integer.class, int.class);
        return type;
    }

    private static void validateFieldType(ProtoBufType type, Class<?> fieldType, Class<?>... validTypes) {
        if (!ReflectionUtils.anyAssignableFrom(fieldType, validTypes)) {
            throw new IllegalArgumentException("Field of type " + fieldType + " cannot be annotated with " + type);
        }
    }

    private static ProtoBufType ensureIsLongField(ProtoBufType type, Class<?> fieldType) {
        validateFieldType(type, fieldType, Long.class, long.class);
        return type;
    }

    private static ProtoBufType inferFieldProtoBufType(Class<?> fieldClass) {
        ProtoBufType builtInType = inferBuiltInProtoBufType(fieldClass);
        if (builtInType != null) {
            return builtInType;
        }
        return inferScalarWrapperOrMessageProtoBufType(fieldClass);
    }

    private static ProtoBufType inferBuiltInProtoBufType(Class<?> fieldClass) {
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
        if (BinaryFieldType.supports(fieldClass)) {
            return ProtoBufType.Bytes;
        }
        if (Map.class.isAssignableFrom(fieldClass)) {
            return ProtoBufType.Message;
        }
        return null;
    }

    private static ProtoBufType inferScalarWrapperOrMessageProtoBufType(Class<?> fieldClass) {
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

    private static ProtoBufType getArrayElementProtoBufType(Field field, Class<?> fieldClass) {
        AnnotatedType componentType = ArrayElementTypeResolver.annotatedElementType(field);
        if (componentType != null && ScalarAnnotationTypeResolver.hasScalarAnnotation(componentType)) {
            return getFieldProtoBufType(componentType, fieldClass);
        }
        return getFieldProtoBufType((AnnotatedElement) field, fieldClass);
    }

    private TypeToken adjustResolvedTypeForSpecializedTypes(TypeToken resolvedType) {
        Type runtimeType = ScalarAnnotationTypeResolver.runtimeType(resolvedType.getRawType());
        if (runtimeType != resolvedType.getRawType()) {
            return TypeToken.of(runtimeType);
        }
        return resolvedType;
    }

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
}
