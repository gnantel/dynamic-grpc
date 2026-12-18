package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.FieldMappingDefaults;
import com.google.protobuf.ByteString;
import com.google.protobuf.Descriptors.EnumValueDescriptor;
import com.google.protobuf.Descriptors.FieldDescriptor;
import java.util.Arrays;
import java.util.Objects;

/**
 * Validates explicit protobuf field defaults against the defaults used by Java message mapping.
 */
@SuppressWarnings("EnumOrdinal")
final class ProtobufDefaultSchemaValidator {
    void validate(FieldDescriptor protobufField, MessageFieldValidation fieldValidation) {
        if (protobufField.hasDefaultValue()) {
            validateExplicitDefault(protobufField, fieldValidation);
        }
    }

    private static void validateExplicitDefault(FieldDescriptor protobufField, MessageFieldValidation fieldValidation) {
        Object mappingDefault = mappingDefault(fieldValidation.javaField());
        if (defaultsEqual(protobufField.getDefaultValue(), mappingDefault)) {
            return;
        }
        fieldValidation.addMismatch(
                "mapped to protobuf descriptor " + protobufField.getFullName()
                        + " declares explicit default " + describeValue(protobufField.getDefaultValue())
                        + " but Java mapping uses " + describeMappingDefault(mappingDefault, protobufField)
                        + "; remove the protobuf default or use the Java mapping default"
        );
    }

    private static Object mappingDefault(FieldMetadata javaField) {
        return FieldMappingDefaults.getDefaultValue(javaField);
    }

    private static boolean defaultsEqual(Object descriptorDefault, Object mappingDefault) {
        return Objects.equals(normalizeDefault(descriptorDefault), normalizeDefault(mappingDefault));
    }

    private static Object normalizeDefault(Object value) {
        if (value instanceof ByteString bytes) {
            return bytes;
        }
        if (value instanceof byte[] bytes) {
            return ByteString.copyFrom(bytes);
        }
        if (value instanceof EnumValueDescriptor enumValue) {
            return enumValue.getNumber();
        }
        if (value instanceof Enum<?> enumValue) {
            return enumValue.ordinal();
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

    private static String describeMappingDefault(Object value, FieldDescriptor protobufField) {
        if (value instanceof Enum<?> enumValue) {
            EnumValueDescriptor descriptorValue = protobufField.getEnumType().findValueByNumber(enumValue.ordinal());
            return descriptorValue == null ? String.valueOf(enumValue.ordinal()) : descriptorValue.getFullName();
        }
        return describeValue(value);
    }
}
