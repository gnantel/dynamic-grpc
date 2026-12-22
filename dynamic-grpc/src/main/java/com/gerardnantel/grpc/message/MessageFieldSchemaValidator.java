package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.ProtoBufType;
import com.gerardnantel.grpc.field.RepeatedCollectionStorage;
import com.google.common.base.Ascii;
import com.google.common.reflect.TypeToken;
import com.google.protobuf.Descriptors.FieldDescriptor;
import java.util.Collection;
import java.util.HashMap;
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
            validateMapParserStorage(resolvedFieldType);
            validateMapComponentTypes(resolvedFieldType);
            return;
        }
        if (RepeatedCollectionStorage.isResolvedSingularCollection(javaField(), resolvedRawType)
                || isCollectionValued(resolvedRawType)) {
            reportSingularCollection(resolvedFieldType);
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
                && !RepeatedCollectionStorage.isRepeatedCollection(resolvedRawType);
    }

    private void reportUnsupportedCollection(TypeToken<?> resolvedFieldType) {
        fieldValidation.addMismatch(
                "has unsupported Java collection type "
                        + resolvedFieldType.getType().getTypeName()
                        + "; repeated fields require java.util.List or java.util.Set and maps require java.util.Map"
        );
    }

    private void validateRepeatedShape(TypeToken<?> resolvedFieldType) {
        if (javaField().isRepeatedArray()) {
            return;
        }
        RepeatedCollectionStorage storage = repeatedCollectionStorage(resolvedFieldType);
        if (storage.isCompatibleDeclaration(resolvedFieldType.getRawType())) {
            return;
        }
        fieldValidation.addMismatch(storage.incompatibleDeclarationMessage(resolvedFieldType.getType()));
    }

    private static RepeatedCollectionStorage repeatedCollectionStorage(TypeToken<?> resolvedFieldType) {
        return RepeatedCollectionStorage.forDeclaredType(resolvedFieldType.getRawType());
    }

    @SuppressWarnings("UnstableApiUsage")
    private void validateRepeatedElementType(TypeToken<?> resolvedFieldType) {
        TypeToken<?> elementType = repeatedElementType(resolvedFieldType);
        RepeatedCollectionStorage storage = javaField().isRepeatedArray() ? null : repeatedCollectionStorage(resolvedFieldType);
        new RepeatedElementSchemaValidator(elementType, storage, fieldValidation).validate();
    }

    @SuppressWarnings("UnstableApiUsage")
    private TypeToken<?> repeatedElementType(TypeToken<?> resolvedFieldType) {
        if (javaField().isRepeatedArray()) {
            return resolvedFieldType.getComponentType();
        }
        Class<?> declarationType = repeatedCollectionStorage(resolvedFieldType).supportedDeclarationType();
        return resolvedFieldType.resolveType(declarationType.getTypeParameters()[0]);
    }

    private void validateMapParserStorage(TypeToken<?> resolvedFieldType) {
        if (resolvedFieldType.getRawType().isAssignableFrom(HashMap.class)) {
            return;
        }
        fieldValidation.addMismatch(
                "declares map Java type "
                        + resolvedFieldType.getType().getTypeName() + " which cannot accept parser-created "
                        + HashMap.class.getName() + "; declare a compatible " + Map.class.getName() + " type"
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

    private void reportSingularCollection(TypeToken<?> resolvedFieldType) {
        fieldValidation.addMismatch(RepeatedCollectionStorage.singularCollectionMessage(resolvedFieldType.getType()));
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

    private FieldMetadata javaField() {
        return fieldValidation.javaField();
    }
}
