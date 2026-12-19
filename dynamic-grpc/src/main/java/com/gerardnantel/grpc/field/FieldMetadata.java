package com.gerardnantel.grpc.field;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import com.google.protobuf.Descriptors.EnumDescriptor;
import com.google.protobuf.InvalidProtocolBufferException;

/**
 * Supplies the reflected Java type and protobuf mapping metadata used to parse, serialize, and validate one message field.
 */
public class FieldMetadata {
    private final Field field;
    private final Class<?> effectiveRawType;
    private final Type effectiveResolvedType;
    private final ProtoBufType protoBufType;
    private final int fieldNumber;
    private final String typeUrl;
    private final String oneOfName;
    private final int tag;
    private EnumMapping enumMapping;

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
        return fieldNumber << 3 | type.getWireType();
    }

    public FieldMetadata copy() {
        FieldMetadata copy = new FieldMetadata(
                field,
                effectiveRawType,
                effectiveResolvedType,
                protoBufType,
                fieldNumber,
                typeUrl,
                oneOfName
        );
        copy.enumMapping = enumMapping;
        return copy;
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

    public boolean isRepeated() {
        return List.class.isAssignableFrom(field.getType());
    }

    public boolean isMap() {
        return Map.class.isAssignableFrom(field.getType());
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

    public void validateAndAttachEnumMapping(EnumDescriptor protobufEnum) {
        EnumMapping candidate = EnumMapping.create(effectiveRawType, protobufEnum);
        if (enumMapping == null) {
            enumMapping = candidate;
            return;
        }
        if (!enumMapping.isEquivalentTo(candidate)) {
            throw new IllegalArgumentException(
                    "Java enum field " + field.getDeclaringClass().getName() + "." + field.getName()
                            + " has conflicting protobuf enum mappings: "
                            + enumMapping.describe() + " and " + candidate.describe()
            );
        }
    }

    public int getEnumNumber(Enum<?> javaValue) {
        return getEnumMapping().numberFor(javaValue);
    }

    private EnumMapping getEnumMapping() {
        if (enumMapping == null) {
            throw new IllegalStateException(
                    "Java enum field " + field.getDeclaringClass().getName() + "." + field.getName()
                            + " requires a ProtoSchema with its protobuf enum descriptor"
            );
        }
        return enumMapping;
    }

    public Object getJavaEnumValue(int number) throws InvalidProtocolBufferException {
        return getEnumMapping().javaValueFor(number);
    }

    Object getEnumDefaultValue() {
        return getEnumMapping().defaultJavaValue();
    }

    boolean hasEnumMapping() {
        return enumMapping != null;
    }
}
