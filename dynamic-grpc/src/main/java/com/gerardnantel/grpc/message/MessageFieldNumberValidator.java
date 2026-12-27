package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Validates groups of Java fields mapped to the same protobuf field number. Schema validation can replace individual fields with inferred
 * oneof membership after the initial grouping, so duplicate checks need the current mappings.
 */
final class MessageFieldNumberValidator {
    private MessageFieldNumberValidator() {
    }

    static void validate(MessageMetadata javaMessage, List<FieldMetadata> discoveredFields, MessageValidation validation) {
        if (discoveredFields.size() < 2) {
            return;
        }
        var javaFields = discoveredFields.stream().map(field -> javaMessage.getFieldMetadata(field.getField())).toList();
        if (areSupportedAnyAlternatives(javaMessage, javaFields)) {
            validateAnyAlternatives(javaMessage, javaFields, validation);
            return;
        }
        reportUnsupportedDuplicateNumbers(javaMessage, javaFields, validation);
    }

    private static boolean areSupportedAnyAlternatives(MessageMetadata javaMessage, List<FieldMetadata> javaFields) {
        return javaFields.stream().allMatch(field -> AnySchemaValidator.isSupportedAlternative(javaMessage, field));
    }

    private static void validateAnyAlternatives(
            MessageMetadata javaMessage,
            List<FieldMetadata> javaFields,
            MessageValidation validation
    ) {
        if (areOutsideOneOfGroups(javaFields)) {
            reportDuplicatePayloadTypeUrls(javaMessage, javaFields, validation);
            return;
        }
        reportUnsupportedOneOfAlternatives(javaMessage, javaFields, validation);
    }

    private static boolean areOutsideOneOfGroups(List<FieldMetadata> javaFields) {
        return javaFields.stream().allMatch(MessageFieldNumberValidator::isOutsideOneOfGroup);
    }

    private static boolean isOutsideOneOfGroup(FieldMetadata javaField) {
        return !javaField.isOneOf();
    }

    private static void reportDuplicatePayloadTypeUrls(
            MessageMetadata javaMessage,
            List<FieldMetadata> javaFields,
            MessageValidation validation
    ) {
        String repeatedPayloads = duplicatePayloadFields(javaFields).entrySet()
                .stream()
                .map(entry -> entry.getKey() + " for fields " + fieldNames(entry.getValue()))
                .collect(Collectors.joining("; "));
        if (repeatedPayloads.isEmpty()) {
            return;
        }
        validation.addMismatch(
                "Java type " + javaMessage.getRawType().getName() + " maps duplicate protobuf field #"
                        + javaFields.get(0).getFieldNumber() + " with repeated @Any payload type URLs: " + repeatedPayloads
                        + "; alternatives sharing a protobuf field number must have distinct payload type URLs"
        );
    }

    private static Map<String, List<FieldMetadata>> duplicatePayloadFields(List<FieldMetadata> javaFields) {
        Map<String, List<FieldMetadata>> fieldsByTypeUrl = javaFields.stream()
                .collect(Collectors.groupingBy(FieldMetadata::getTypeUrl, LinkedHashMap::new, Collectors.toList()));
        fieldsByTypeUrl.values().removeIf(fields -> fields.size() < 2);
        return fieldsByTypeUrl;
    }

    private static String fieldNames(List<FieldMetadata> javaFields) {
        return javaFields.stream()
                .map(field -> "'" + field.getField().getName() + "'")
                .sorted()
                .collect(Collectors.joining(", "));
    }

    private static void reportUnsupportedOneOfAlternatives(
            MessageMetadata javaMessage,
            List<FieldMetadata> javaFields,
            MessageValidation validation
    ) {
        List<FieldMetadata> oneOfFields = javaFields.stream().filter(FieldMetadata::isOneOf).toList();
        validation.addMismatch(
                "Java type " + javaMessage.getRawType().getName() + " maps @Any alternatives " + fieldNames(javaFields)
                        + " to duplicate protobuf field #"
                        + javaFields.get(0).getFieldNumber()
                        + " while oneof membership applies to "
                        + fieldNames(oneOfFields)
                        + "; duplicate-number @Any alternatives cannot participate in a oneof because parsing retains only the first alternative's"
                        + " clearing wrapper; map each alternative to a distinct protobuf field number"
        );
    }

    private static void reportUnsupportedDuplicateNumbers(
            MessageMetadata javaMessage,
            List<FieldMetadata> javaFields,
            MessageValidation validation
    ) {
        validation.addMismatch(
                "Java type " + javaMessage.getRawType().getName() + " maps fields " + fieldNames(javaFields)
                        + " to duplicate protobuf field #"
                        + javaFields.get(0).getFieldNumber()
                        + "; duplicate numbers are supported only when every field is a singular message annotated with @Any"
        );
    }
}
