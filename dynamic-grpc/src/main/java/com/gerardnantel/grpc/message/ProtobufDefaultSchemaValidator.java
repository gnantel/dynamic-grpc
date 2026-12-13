package com.gerardnantel.grpc.message;

import static com.gerardnantel.grpc.message.MessageValidationDiagnostics.formatJavaFieldLocation;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.writer.FieldWriterFactory;
import com.google.protobuf.ByteString;
import com.google.protobuf.Descriptors.EnumValueDescriptor;
import com.google.protobuf.Descriptors.FieldDescriptor;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Validates explicit protobuf field defaults against the defaults used by Java message mapping.
 */
@SuppressWarnings("EnumOrdinal")
final class ProtobufDefaultSchemaValidator {
    private final FieldWriterFactory fieldWriterFactory;

    ProtobufDefaultSchemaValidator(FieldWriterFactory fieldWriterFactory) {
        this.fieldWriterFactory = fieldWriterFactory;
    }

    void validate(
            MessageMetadata javaMessage,
            FieldMetadata javaField,
            FieldDescriptor protobufField,
            List<String> mismatches
    ) {
        if (!protobufField.hasDefaultValue()) {
            return;
        }
        Object mappingDefault = mappingDefault(javaField);
        if (defaultsEqual(protobufField.getDefaultValue(), mappingDefault)) {
            return;
        }
        mismatches.add(
                formatJavaFieldLocation(javaMessage, javaField) + " mapped to protobuf descriptor " + protobufField.getFullName()
                        + " declares explicit default " + describeValue(protobufField.getDefaultValue())
                        + " but Java mapping uses " + describeMappingDefault(mappingDefault, protobufField)
                        + "; remove the protobuf default or use the Java mapping default"
        );
    }

    private Object mappingDefault(FieldMetadata javaField) {
        return fieldWriterFactory.create(javaField).getDefaultValue();
    }

    private boolean defaultsEqual(Object descriptorDefault, Object mappingDefault) {
        return Objects.equals(normalizeDefault(descriptorDefault), normalizeDefault(mappingDefault));
    }

    private Object normalizeDefault(Object value) {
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

    private String describeValue(Object value) {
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

    private String describeMappingDefault(Object value, FieldDescriptor protobufField) {
        if (value instanceof Enum<?> enumValue) {
            EnumValueDescriptor descriptorValue = protobufField.getEnumType().findValueByNumber(enumValue.ordinal());
            return descriptorValue == null ? String.valueOf(enumValue.ordinal()) : descriptorValue.getFullName();
        }
        return describeValue(value);
    }
}
