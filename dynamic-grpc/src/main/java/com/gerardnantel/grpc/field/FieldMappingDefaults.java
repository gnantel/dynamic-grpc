package com.gerardnantel.grpc.field;

import com.google.common.reflect.TypeToken;
import com.google.protobuf.ByteString;
import java.util.Map;

/**
 * Provides the Java default values used by protobuf field mapping.
 */
public final class FieldMappingDefaults {
    private static final byte[] EMPTY_BYTES = new byte[] {};
    private static final long DEFAULT_LONG = 0L;
    private static final int DEFAULT_INT = 0;
    private static final boolean DEFAULT_BOOL = false;
    private static final String DEFAULT_STRING = "";

    private FieldMappingDefaults() {
    }

    public static Object getDefaultValue(FieldMetadata fieldMetadata) {
        return switch (fieldMetadata.getProtoBufType()) {
            case Double -> 0.0;
            case Float -> 0.0f;
            case Int64, UInt64, Fixed64, SFixed64, SInt64 -> DEFAULT_LONG;
            case Int32, UInt32, Fixed32, SFixed32, SInt32 -> DEFAULT_INT;
            case Bool -> DEFAULT_BOOL;
            case String -> DEFAULT_STRING;
            case Bytes -> bytesDefault(fieldMetadata);
            case Enum -> getEnumDefaultValue(fieldMetadata);
            case Message -> null;
            default -> throw new IllegalStateException("Unhandled field protobuf type " + fieldMetadata.getProtoBufType());
        };
    }

    private static Object bytesDefault(FieldMetadata field) {
        return switch (BinaryFieldType.forField(field)) {
            case BYTE_ARRAY -> EMPTY_BYTES;
            case BYTE_STRING -> ByteString.EMPTY;
            case BYTE_BUFFER -> ByteString.EMPTY.asReadOnlyByteBuffer();
        };
    }

    private static Object getEnumDefaultValue(FieldMetadata fieldMetadata) {
        if (fieldMetadata.hasEnumMapping()) {
            return fieldMetadata.getEnumDefaultValue();
        }
        return null;
    }

    public static Object mapKeyDefault(TypeToken<?> resolvedMapType) {
        Class<?> declaredKeyType = resolvedMapType.resolveType(Map.class.getTypeParameters()[0]).getRawType();
        var keyType = ScalarAnnotationTypeResolver.runtimeType(declaredKeyType);
        if (keyType == Integer.class) {
            return DEFAULT_INT;
        }
        if (keyType == Long.class) {
            return DEFAULT_LONG;
        }
        if (keyType == Boolean.class) {
            return DEFAULT_BOOL;
        }
        return keyType == String.class ? DEFAULT_STRING : null;
    }
}
