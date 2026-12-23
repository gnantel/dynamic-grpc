package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.FieldMappingDefaults;
import com.google.protobuf.ByteString;
import com.google.protobuf.Descriptors.EnumValueDescriptor;
import com.google.protobuf.Descriptors.FieldDescriptor;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Objects;

/**
 * Validates explicit protobuf field defaults against the defaults used by Java message mapping.
 */
final class ProtobufDefaultSchemaValidator {
    void validate(FieldDescriptor protobufField, MessageFieldValidation fieldValidation) {
        if (protobufField.hasDefaultValue()) {
            validateExplicitDefault(protobufField, fieldValidation);
        }
    }

    private static void validateExplicitDefault(FieldDescriptor protobufField, MessageFieldValidation fieldValidation) {
        Object mappingDefault = mappingDefault(fieldValidation.javaField());
        if (hasUnmappedEnumDefault(protobufField, mappingDefault)) {
            return;
        }
        if (defaultsEqual(protobufField, mappingDefault, fieldValidation.javaField())) {
            return;
        }
        fieldValidation.addMismatch(
                "mapped to protobuf descriptor " + protobufField.getFullName()
                        + " declares explicit default " + describeValue(protobufField.getDefaultValue())
                        + " but Java mapping uses "
                        + describeMappingDefault(mappingDefault, protobufField, fieldValidation.javaField())
                        + "; remove the protobuf default or use the Java mapping default"
        );
    }

    private static Object mappingDefault(FieldMetadata javaField) {
        return FieldMappingDefaults.getDefaultValue(javaField);
    }

    private static boolean hasUnmappedEnumDefault(FieldDescriptor protobufField, Object mappingDefault) {
        return protobufField.getType() == FieldDescriptor.Type.ENUM && mappingDefault == null;
    }

    private static boolean defaultsEqual(
            FieldDescriptor protobufField,
            Object mappingDefault,
            FieldMetadata javaField
    ) {
        return Objects.equals(
                normalizeDescriptorDefault(protobufField.getDefaultValue()),
                normalizeMappingDefault(mappingDefault, javaField)
        );
    }

    private static Object normalizeDescriptorDefault(Object value) {
        if (value instanceof ByteString bytes) {
            return bytes;
        }
        if (value instanceof EnumValueDescriptor enumValue) {
            return enumValue.getNumber();
        }
        return value;
    }

    private static Object normalizeMappingDefault(Object value, FieldMetadata javaField) {
        if (value instanceof byte[] bytes) {
            return ByteString.copyFrom(bytes);
        }
        if (value instanceof ByteBuffer buffer) {
            return ByteString.copyFrom(buffer.duplicate());
        }
        if (value instanceof Enum<?> enumValue) {
            return javaField.getEnumNumber(enumValue);
        }
        return value;
    }

    private static String describeValue(Object value) {
        if (value instanceof String string) {
            return "'" + string + "'";
        }
        if (value instanceof ByteString bytes) {
            return "bytes " + Arrays.toString(bytes.toByteArray());
        }
        if (value instanceof byte[] bytes) {
            return "bytes " + Arrays.toString(bytes);
        }
        if (value instanceof EnumValueDescriptor enumValue) {
            return enumValue.getFullName();
        }
        return String.valueOf(value);
    }

    private static String describeMappingDefault(
            Object value,
            FieldDescriptor protobufField,
            FieldMetadata javaField
    ) {
        if (value instanceof Enum<?> enumValue) {
            int number = javaField.getEnumNumber(enumValue);
            return protobufField.getEnumType().findValueByNumber(number).getFullName();
        }
        return describeValue(normalizeMappingDefault(value, javaField));
    }
}
