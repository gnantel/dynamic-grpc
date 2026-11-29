package com.gerardnantel.grpc.field;

import java.lang.reflect.Field;
import java.lang.reflect.Type;

/**
 * Represents the metadata associated with a {@link Field}. Includes information available in the proto schema such as the field number and
 * the proto type of the field which indicates how it is serialized. Also includes the raw and resolved Java types.
 */
// TODO: Replace uses of getField().getType() by isRepeated() and isMap() perhaps?
public class FieldMetadata {
    private final Field field;
    private final Class<?> effectiveRawType;
    private final Type effectiveResolvedType;
    private final ProtoBufType protoBufType;
    private final int fieldNumber;
    private final String typeUrl;
    private final String oneOfName;
    private final int tag;

    public FieldMetadata(
            Field field,
            Class<?> effectiveRawType,
            Type effectiveResolvedType,
            ProtoBufType protoBufType,
            int fieldNumber,
            String typeUrl,
            String oneOfName
    ) {
        this.field = field;
        this.effectiveRawType = effectiveRawType;
        this.effectiveResolvedType = effectiveResolvedType;
        this.protoBufType = protoBufType;
        this.fieldNumber = fieldNumber;
        this.typeUrl = typeUrl;
        this.oneOfName = oneOfName;
        tag = determineTag(fieldNumber, protoBufType);
    }

    private static int determineTag(int fieldNumber, ProtoBufType type) {
        return fieldNumber << 3
                | type.getWireType();
    }

    public Field getField() {
        return field;
    }

    public Class<?> getEffectiveRawType() {
        return effectiveRawType;
    }

    public Type getEffectiveResolvedType() {
        return effectiveResolvedType;
    }

    public ProtoBufType getProtoBufType() {
        return protoBufType;
    }

    public int getFieldNumber() {
        return fieldNumber;
    }

    public int getTag() {
        return tag;
    }

    public boolean isAny() {
        return typeUrl != null;
    }

    public String getTypeUrl() {
        return typeUrl;
    }

    public boolean isOneOf() {
        // oneOfName is always either null or not blank
        return oneOfName != null;
    }

    public String getOneOfName() {
        return oneOfName;
    }
}
