package com.gerardnantel.grpc.message;

import static com.gerardnantel.grpc.message.MessageValidationDiagnostics.formatJavaFieldLocation;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.writer.FieldWriterFactory;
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

    MessageFieldSchemaValidator(FieldWriterFactory fieldWriterFactory) {
        defaultValidator = new ProtobufDefaultSchemaValidator(fieldWriterFactory);
    }

    void validate(
            MessageMetadata javaMessage,
            FieldMetadata javaField,
            FieldDescriptor protobufField,
            List<String> mismatches
    ) {
        validateCollectionShape(javaMessage, javaField, mismatches);
        validateCardinality(javaMessage, javaField, protobufField, mismatches);
        validateRequiredField(javaMessage, javaField, protobufField, mismatches);
        if (validateType(javaMessage, javaField, protobufField, mismatches)) {
            defaultValidator.validate(javaMessage, javaField, protobufField, mismatches);
        }
        validateOneOf(javaMessage, javaField, protobufField, mismatches);
    }

    @SuppressWarnings("UnstableApiUsage")
    private void validateCollectionShape(
            MessageMetadata javaMessage,
            FieldMetadata javaField,
            List<String> mismatches
    ) {
        TypeToken<?> resolvedFieldType = javaMessage.resolveDeclaredFieldType(javaField);
        Class<?> resolvedRawType = resolvedFieldType.getRawType();
        if (isUnsupportedCollectionType(resolvedRawType)) {
            reportUnsupportedCollection(javaMessage, javaField, resolvedFieldType, mismatches);
            return;
        }
        if (javaField.isRepeated()) {
            validateParserCollectionAssignment(
                    javaMessage,
                    javaField,
                    resolvedFieldType,
                    ArrayList.class,
                    List.class,
                    mismatches
            );
            validateRepeatedElementType(javaMessage, javaField, resolvedFieldType, mismatches);
            return;
        }
        if (javaField.isMap()) {
            validateParserCollectionAssignment(javaMessage, javaField, resolvedFieldType, HashMap.class, Map.class, mismatches);
            validateMapComponentTypes(javaMessage, javaField, resolvedFieldType, mismatches);
            return;
        }
        if (!isCollectionValued(resolvedRawType)) {
            return;
        }
        mismatches.add(
                formatJavaFieldLocation(javaMessage, javaField) + " resolves to Java collection type "
                        + resolvedFieldType.getType().getTypeName()
                        + " but field metadata is singular; repeated fields require a declared java.util.List and maps require a declared"
                        + " java.util.Map"
        );
    }

    private boolean isUnsupportedCollectionType(Class<?> resolvedRawType) {
        return Collection.class.isAssignableFrom(resolvedRawType) && !List.class.isAssignableFrom(resolvedRawType);
    }

    private void reportUnsupportedCollection(
            MessageMetadata javaMessage,
            FieldMetadata javaField,
            TypeToken<?> resolvedFieldType,
            List<String> mismatches
    ) {
        mismatches.add(
                formatJavaFieldLocation(javaMessage, javaField) + " has unsupported Java collection type "
                        + resolvedFieldType.getType().getTypeName()
                        + "; repeated fields require java.util.List and maps require java.util.Map"
        );
    }

    private void validateParserCollectionAssignment(
            MessageMetadata javaMessage,
            FieldMetadata javaField,
            TypeToken<?> resolvedFieldType,
            Class<?> parserCollectionType,
            Class<?> supportedDeclarationType,
            List<String> mismatches
    ) {
        if (resolvedFieldType.getRawType().isAssignableFrom(parserCollectionType)) {
            return;
        }
        mismatches.add(
                formatJavaFieldLocation(javaMessage, javaField) + " declares " + collectionKind(javaField) + " Java type "
                        + resolvedFieldType.getType().getTypeName() + " which cannot accept parser-created "
                        + parserCollectionType.getName() + "; declare a compatible " + supportedDeclarationType.getName() + " type"
        );
    }

    private String collectionKind(FieldMetadata javaField) {
        return javaField.isRepeated() ? "repeated" : "map";
    }

    @SuppressWarnings("UnstableApiUsage")
    private void validateRepeatedElementType(
            MessageMetadata javaMessage,
            FieldMetadata javaField,
            TypeToken<?> resolvedFieldType,
            List<String> mismatches
    ) {
        TypeToken<?> elementType = resolvedFieldType.resolveType(List.class.getTypeParameters()[0]);
        if (!isCollectionValued(elementType.getRawType())) {
            return;
        }
        mismatches.add(
                formatJavaFieldLocation(javaMessage, javaField) + " has unsupported repeated element type "
                        + elementType.getType().getTypeName() + "; repeated field elements cannot be collection-valued"
        );
    }

    private boolean isCollectionValued(Class<?> type) {
        return Collection.class.isAssignableFrom(type) || Map.class.isAssignableFrom(type);
    }

    @SuppressWarnings("UnstableApiUsage")
    private void validateMapComponentTypes(
            MessageMetadata javaMessage,
            FieldMetadata javaField,
            TypeToken<?> resolvedFieldType,
            List<String> mismatches
    ) {
        validateMapComponentType(javaMessage, javaField, resolvedFieldType, 0, "key", mismatches);
        validateMapComponentType(javaMessage, javaField, resolvedFieldType, 1, "value", mismatches);
    }

    @SuppressWarnings("UnstableApiUsage")
    private void validateMapComponentType(
            MessageMetadata javaMessage,
            FieldMetadata javaField,
            TypeToken<?> resolvedFieldType,
            int typeParameterIndex,
            String componentName,
            List<String> mismatches
    ) {
        TypeToken<?> componentType = resolvedFieldType.resolveType(Map.class.getTypeParameters()[typeParameterIndex]);
        if (!isCollectionValued(componentType.getRawType())) {
            return;
        }
        mismatches.add(
                formatJavaFieldLocation(javaMessage, javaField) + " has unsupported map " + componentName + " type "
                        + componentType.getType().getTypeName() + "; protobuf map keys and values cannot be collection-valued"
        );
    }

    private void validateCardinality(
            MessageMetadata javaMessage,
            FieldMetadata javaField,
            FieldDescriptor protobufField,
            List<String> mismatches
    ) {
        if (hasMatchingCardinality(javaField, protobufField)) {
            return;
        }

        String expected = javaField.isMap()
                ? "a protobuf map"
                : javaField.isRepeated() ? "a repeated non-map field" : "a singular field";
        mismatches.add(
                formatJavaFieldLocation(javaMessage, javaField) + " mapped to protobuf descriptor " + protobufField.getFullName()
                        + " expects " + expected + " but descriptor cardinality is " + describeCardinality(protobufField)
        );
    }

    private boolean hasMatchingCardinality(FieldMetadata javaField, FieldDescriptor protobufField) {
        if (javaField.isMap()) {
            return protobufField.isMapField();
        }
        if (javaField.isRepeated()) {
            return protobufField.isRepeated() && !protobufField.isMapField();
        }
        return !protobufField.isRepeated();
    }

    private String describeCardinality(FieldDescriptor protobufField) {
        if (protobufField.isMapField()) {
            return "map";
        }
        return protobufField.isRepeated() ? "repeated" : "singular";
    }

    private void validateRequiredField(
            MessageMetadata javaMessage,
            FieldMetadata javaField,
            FieldDescriptor protobufField,
            List<String> mismatches
    ) {
        if (!protobufField.isRequired()) {
            return;
        }
        mismatches.add(
                formatJavaFieldLocation(javaMessage, javaField) + " mapped to required protobuf descriptor "
                        + protobufField.getFullName()
                        + "; proto2 required fields are unsupported because Java default values may be omitted during serialization"
        );
    }

    private boolean validateType(
            MessageMetadata javaMessage,
            FieldMetadata javaField,
            FieldDescriptor protobufField,
            List<String> mismatches
    ) {
        FieldDescriptor.Type expectedType = FieldDescriptor.Type.valueOf(Ascii.toUpperCase(javaField.getProtoBufType().name()));
        if (protobufField.getType() == expectedType) {
            return true;
        }
        mismatches.add(
                formatJavaFieldLocation(javaMessage, javaField) + " mapped to protobuf descriptor " + protobufField.getFullName()
                        + " expects protobuf type " + expectedType + " but descriptor type is " + protobufField.getType()
        );
        return false;
    }

    private void validateOneOf(
            MessageMetadata javaMessage,
            FieldMetadata javaField,
            FieldDescriptor protobufField,
            List<String> mismatches
    ) {
        String protobufOneOfName = protobufField.getRealContainingOneof() == null
                ? null
                : protobufField.getRealContainingOneof().getName();
        if (javaField.isOneOf() && javaField.getOneOfName().equals(protobufOneOfName)) {
            return;
        }
        if (!javaField.isOneOf() && protobufOneOfName == null) {
            return;
        }

        String expected = javaField.isOneOf() ? "oneof '" + javaField.getOneOfName() + "'" : "no oneof";
        String actual = protobufOneOfName == null ? "no oneof" : "oneof '" + protobufOneOfName + "'";
        mismatches.add(
                formatJavaFieldLocation(javaMessage, javaField) + " mapped to protobuf descriptor " + protobufField.getFullName()
                        + " expects membership in " + expected + " but descriptor has " + actual
        );
    }

}
