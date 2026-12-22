package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.ProtoBufType;
import com.google.common.base.Ascii;
import com.google.common.reflect.TypeToken;
import com.google.protobuf.Descriptors.FieldDescriptor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        validateOneOf();
        return validatedJavaField;
    }

    @SuppressWarnings("UnstableApiUsage")
    private void validateCollectionShape() {
        TypeToken<?> resolvedFieldType = javaMessage().resolveDeclaredFieldType(javaField());
        Class<?> resolvedRawType = resolvedFieldType.getRawType();
        if (isUnsupportedCollectionType(resolvedRawType)) {
            reportUnsupportedCollection(resolvedFieldType);
            return;
        }
        if (javaField().isRepeated()) {
            validateRepeatedShape(resolvedFieldType);
            validateRepeatedElementType(resolvedFieldType);
            return;
        }

        if (javaField().isMap()) {
            validateParserCollectionAssignment(resolvedFieldType, HashMap.class, Map.class);
            validateMapComponentTypes(resolvedFieldType);
            return;
        }
        if (isCollectionValued(resolvedRawType)) {
            reportSingularCollection(resolvedFieldType);
            return;
        }
        if (isUnsupportedSingularArray(resolvedRawType)) {
            reportSingularArray(resolvedFieldType);
        }
    }

    private static boolean isUnsupportedCollectionType(Class<?> resolvedRawType) {
        return Collection.class.isAssignableFrom(resolvedRawType) && !List.class.isAssignableFrom(resolvedRawType);
    }

    private void reportUnsupportedCollection(TypeToken<?> resolvedFieldType) {
        fieldValidation.addMismatch(
                "has unsupported Java collection type "
                        + resolvedFieldType.getType().getTypeName()
                        + "; repeated fields require java.util.List and maps require java.util.Map"
        );
    }

    private void validateRepeatedShape(TypeToken<?> resolvedFieldType) {
        if (javaField().isRepeatedArray()) {
            return;
        }
        validateParserCollectionAssignment(resolvedFieldType, ArrayList.class, List.class);
    }

    private void validateParserCollectionAssignment(
            TypeToken<?> resolvedFieldType,
            Class<?> parserCollectionType,
            Class<?> supportedDeclarationType
    ) {
        if (resolvedFieldType.getRawType().isAssignableFrom(parserCollectionType)) {
            return;
        }
        fieldValidation.addMismatch(
                "declares " + collectionKind() + " Java type "
                        + resolvedFieldType.getType().getTypeName() + " which cannot accept parser-created "
                        + parserCollectionType.getName() + "; declare a compatible " + supportedDeclarationType.getName() + " type"
        );
    }

    private String collectionKind() {
        return javaField().isRepeated() ? "repeated" : "map";
    }

    @SuppressWarnings("UnstableApiUsage")
    private void validateRepeatedElementType(TypeToken<?> resolvedFieldType) {
        TypeToken<?> elementType = repeatedElementType(resolvedFieldType);
        if (!isUnsupportedRepeatedElement(elementType.getRawType())) {
            return;
        }
        fieldValidation.addMismatch(
                "has unsupported repeated element type "
                        + elementType.getType().getTypeName()
                        + "; repeated field elements cannot be collection-valued or nested arrays"
        );
    }

    @SuppressWarnings("UnstableApiUsage")
    private TypeToken<?> repeatedElementType(TypeToken<?> resolvedFieldType) {
        if (javaField().isRepeatedArray()) {
            return resolvedFieldType.getComponentType();
        }
        return resolvedFieldType.resolveType(List.class.getTypeParameters()[0]);
    }

    private static boolean isUnsupportedRepeatedElement(Class<?> elementType) {
        return isCollectionValued(elementType) || isUnsupportedNestedArray(elementType);
    }

    private static boolean isCollectionValued(Class<?> type) {
        return Collection.class.isAssignableFrom(type) || Map.class.isAssignableFrom(type);
    }

    private static boolean isUnsupportedNestedArray(Class<?> elementType) {
        return elementType.isArray() && elementType != byte[].class;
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

    private void reportSingularCollection(TypeToken<?> resolvedFieldType) {
        fieldValidation.addMismatch(
                "resolves to Java collection type "
                        + resolvedFieldType.getType().getTypeName()
                        + " but field metadata is singular; repeated fields require a declared java.util.List and maps require a declared"
                        + " java.util.Map"
        );
    }

    private static boolean isUnsupportedSingularArray(Class<?> type) {
        return type.isArray() && type != byte[].class;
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

    private void validateOneOf() {
        String protobufOneOfName = protobufField.getRealContainingOneof() == null
                ? null
                : protobufField.getRealContainingOneof().getName();
        if (hasMatchingOneOf(protobufOneOfName)) {
            return;
        }

        String expected = javaField().isOneOf() ? "oneof '" + javaField().getOneOfName() + "'" : "no oneof";
        String actual = protobufOneOfName == null ? "no oneof" : "oneof '" + protobufOneOfName + "'";
        fieldValidation.addMismatch(
                "mapped to protobuf descriptor " + protobufField.getFullName()
                        + " expects membership in " + expected + " but descriptor has " + actual
        );
    }

    private boolean hasMatchingOneOf(String protobufOneOfName) {
        if (javaField().isOneOf()) {
            return javaField().getOneOfName().equals(protobufOneOfName);
        }
        return protobufOneOfName == null;
    }

    private MessageMetadata javaMessage() {
        return fieldValidation.javaMessage();
    }

    private FieldMetadata javaField() {
        return fieldValidation.javaField();
    }

}
