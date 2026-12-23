package com.gerardnantel.grpc.field;

import com.google.protobuf.ByteString;

/**
 * Provides the Java default values used by protobuf field mapping.
 */
public final class FieldMappingDefaults {
    private static final byte[] EMPTY_BYTES = new byte[] {};

    private FieldMappingDefaults() {
    }

    public static Object getDefaultValue(FieldMetadata fieldMetadata) {
        return switch (fieldMetadata.getProtoBufType()) {
            case Double -> 0.0;
            case Float -> 0.0f;
            case Int64, UInt64, Fixed64, SFixed64, SInt64 -> 0L;
            case Int32, UInt32, Fixed32, SFixed32, SInt32 -> 0;
            case Bool -> false;
            case String -> "";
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
}
