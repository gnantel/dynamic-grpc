package com.gerardnantel.grpc.field;

import com.google.protobuf.ByteString;
import java.nio.ByteBuffer;
import java.util.Map;

/**
 * Distinguishes Java representations that share the protobuf bytes wire type. The resolved element type selects the same representation for
 * singular fields and repeated elements.
 */
public enum BinaryFieldType {
    BYTE_ARRAY,
    BYTE_STRING,
    BYTE_BUFFER;

    private static final Map<Class<?>, BinaryFieldType> representations = Map.of(
            byte[].class,
            BYTE_ARRAY,
            ByteString.class,
            BYTE_STRING,
            ByteBuffer.class,
            BYTE_BUFFER
    );

    static boolean supports(Class<?> type) {
        return representations.containsKey(type);
    }

    public static BinaryFieldType forField(FieldMetadata field) {
        Class<?> type = field.getEffectiveRawType();
        BinaryFieldType representation = representations.get(type);
        if (representation == null) {
            throw new IllegalArgumentException("Unsupported protobuf bytes type " + type.getTypeName());
        }
        return representation;
    }
}
