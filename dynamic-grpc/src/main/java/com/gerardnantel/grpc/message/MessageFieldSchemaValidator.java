package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.ProtoBufType;
import com.gerardnantel.grpc.field.RepeatedFieldValidator;
import com.google.common.base.Ascii;
import com.google.common.reflect.TypeToken;
import com.google.protobuf.Descriptors.FieldDescriptor;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;

/**
 * Validates one mapped Java field against its protobuf descriptor.
 */
final class MessageFieldSchemaValidator {
    private final ProtobufDefaultSchemaValidator defaultValidator;
    private final FieldDescriptor protobufField;
    private final MessageFieldValidation fieldValidation;

    MessageFieldSchemaValidator(
            ProtobufDefaultSchemaValidator defaultValidator,
            FieldDescriptor protobufField,
            MessageFieldValidation fieldValidation
    ) {
        this.defaultValidator = defaultValidator;
        this.protobufField = protobufField;
        this.fieldValidation = fieldValidation;
    }

    FieldMetadata validate() {
        validateCollectionShape();
        validateCardinality();
        validateRequiredField();
        FieldMetadata validatedJavaField = javaField();
        if (validateType()) {
            validatedJavaField = validateEnumMappingAndDefault();
        }
        return resolveOneOf(validatedJavaField);
    }

    @SuppressWarnings("UnstableApiUsage")
    private void validateCollectionShape() {
        TypeToken<?> resolvedFieldType = javaMessage().resolveDeclaredFieldType(javaField());
        Class<?> resolvedRawType = resolvedFieldType.getRawType();
        if (isUnsupportedCollectionType(resolvedRawType)) {
            reportUnsupportedCollection(resolvedFieldType);
            return;
        }
        if (javaField().isMap()) {
            MapFieldValidator.validateAssignment(resolvedFieldType, fieldValidation::addMismatch);
            validateMapComponentTypes(resolvedFieldType);
            return;
        }
        if (javaField().isRepeated() || isCollectionValued(resolvedRawType)) {
            RepeatedFieldValidator.validate(javaField(), resolvedFieldType, fieldValidation::addMismatch);
            return;
        }
        if (FieldMetadata.isRepeatedArrayType(resolvedRawType)) {
            reportSingularArray(resolvedFieldType);
        }
    }

    private MessageMetadata javaMessage() {
        return fieldValidation.javaMessage();
    }

    private static boolean isUnsupportedCollectionType(Class<?> resolvedRawType) {
        return Collection.class.isAssignableFrom(resolvedRawType)
                && !FieldMetadata.isRepeatedCollectionType(resolvedRawType);
    }

    private void reportUnsupportedCollection(TypeToken<?> resolvedFieldType) {
        fieldValidation.addMismatch(
                "has unsupported Java collection type "
                        + resolvedFieldType.getType().getTypeName()
                        + "; repeated fields require java.util.List or java.util.Set and maps require java.util.Map"
        );
    }

    @SuppressWarnings("UnstableApiUsage")
    private void validateMapComponentTypes(TypeToken<?> resolvedFieldType) {
        validateMapComponentType(resolvedFieldType, 0, "key");
        validateMapComponentType(resolvedFieldType, 1, "value");
    }

    @SuppressWarnings("UnstableApiUsage")
    private void validateMapComponentType(
            TypeToken<?> resolvedFieldType,
            int typeParameterIndex,
            String componentName
    ) {
        TypeToken<?> componentType = resolvedFieldType.resolveType(Map.class.getTypeParameters()[typeParameterIndex]);
        if (!isCollectionValued(componentType.getRawType())) {
            return;
        }
        fieldValidation.addMismatch(
                "has unsupported map " + componentName + " type "
                        + componentType.getType().getTypeName() + "; protobuf map keys and values cannot be collection-valued"
        );
    }

    private static boolean isCollectionValued(Class<?> type) {
        return Collection.class.isAssignableFrom(type) || Map.class.isAssignableFrom(type);
    }

    private void reportSingularArray(TypeToken<?> resolvedFieldType) {
        fieldValidation.addMismatch(
                "resolves to Java array type "
                        + resolvedFieldType.getType().getTypeName()
                        + " but field metadata is singular; repeated arrays require a declared Java array field"
        );
    }

    private void validateCardinality() {
        if (hasMatchingCardinality()) {
            return;
        }

        String expected = javaField().isMap()
                ? "a protobuf map"
                : javaField().isRepeated() ? "a repeated non-map field" : "a singular field";
        fieldValidation.addMismatch(
                "mapped to protobuf descriptor " + protobufField.getFullName()
                        + " expects " + expected + " but descriptor cardinality is " + describeCardinality()
        );
    }

    private boolean hasMatchingCardinality() {
        if (javaField().isMap()) {
            return protobufField.isMapField();
        }
        if (javaField().isRepeated()) {
            return protobufField.isRepeated() && !protobufField.isMapField();
        }
        return !protobufField.isRepeated();
    }

    private String describeCardinality() {
        if (protobufField.isMapField()) {
            return "map";
        }
        return protobufField.isRepeated() ? "repeated" : "singular";
    }

    private void validateRequiredField() {
        if (protobufField.isRequired()) {
            fieldValidation.addMismatch(
                    "mapped to required protobuf descriptor "
                            + protobufField.getFullName()
                            + "; proto2 required fields are unsupported because Java default values may be omitted during serialization"
            );
        }
    }

    private boolean validateType() {
        FieldDescriptor.Type expectedType = FieldDescriptor.Type.valueOf(Ascii.toUpperCase(javaField().getProtoBufType().name()));
        if (protobufField.getType() == expectedType) {
            return true;
        }
        fieldValidation.addMismatch(
                "mapped to protobuf descriptor " + protobufField.getFullName()
                        + " expects protobuf type " + expectedType + " but descriptor type is " + protobufField.getType()
        );
        return false;
    }

    private FieldMetadata validateEnumMappingAndDefault() {
        FieldMetadata validatedJavaField = validateEnumMapping();
        if (validatedJavaField != null) {
            defaultValidator.validate(protobufField, fieldValidation.withJavaField(validatedJavaField));
            return validatedJavaField;
        }
        return javaField();
    }

    private FieldMetadata validateEnumMapping() {
        if (javaField().getProtoBufType() != ProtoBufType.Enum) {
            return javaField();
        }
        try {
            return javaField().withValidatedEnumMapping(protobufField.getEnumType());
        } catch (IllegalArgumentException exception) {
            fieldValidation.addMismatch(exception.getMessage());
            return null;
        }
    }

    private FieldMetadata resolveOneOf(FieldMetadata field) {
        var group = protobufField.getRealContainingOneof();
        String groupName = group == null ? null : group.getName();
        if (Objects.equals(field.getOneOfName(), groupName)) {
            return field;
        }
        if (field.isOneOf()) {
            reportOneOfMismatch(field.getOneOfName(), groupName);
            return field;
        }
        if (field.getEffectiveRawType().isPrimitive()) {
            fieldValidation.addMismatch("must use a nullable Java type for oneof '" + groupName + "'");
            return field;
        }
        return field.withInferredOneOf(groupName);
    }

    private void reportOneOfMismatch(String expectedName, String actualName) {
        String actual = actualName == null ? "no oneof" : "oneof '" + actualName + "'";
        fieldValidation.addMismatch(
                "mapped to protobuf descriptor " + protobufField.getFullName()
                        + " expects membership in oneof '" + expectedName + "' but descriptor has " + actual
        );
    }

    private FieldMetadata javaField() {
        return fieldValidation.javaField();
    }
}
