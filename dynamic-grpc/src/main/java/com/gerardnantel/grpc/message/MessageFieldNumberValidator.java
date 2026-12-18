package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Validates groups of Java fields mapped to the same protobuf field number.
 */
final class MessageFieldNumberValidator {
    private MessageFieldNumberValidator() {
    }

    static void validate(MessageMetadata javaMessage, List<FieldMetadata> javaFields, List<String> mismatches) {
        if (javaFields.size() < 2) {
            return;
        }
        if (!areSupportedAnyAlternatives(javaMessage, javaFields)) {
            reportUnsupportedDuplicateNumbers(javaMessage, javaFields, mismatches);
            return;
        }
        reportDuplicatePayloadTypeUrls(javaMessage, javaFields, mismatches);
    }

    private static boolean areSupportedAnyAlternatives(MessageMetadata javaMessage, List<FieldMetadata> javaFields) {
        return javaFields.stream().noneMatch(field -> AnySchemaValidator.isUnsupportedAlternative(javaMessage, field));
    }

    private static void reportUnsupportedDuplicateNumbers(
            MessageMetadata javaMessage,
            List<FieldMetadata> javaFields,
            List<String> mismatches
    ) {
        mismatches.add(
                "Java type " + javaMessage.getRawType().getName() + " maps fields " + fieldNames(javaFields)
                        + " to duplicate protobuf field #"
                        + javaFields.get(0).getFieldNumber()
                        + "; duplicate numbers are supported only when every field is a singular message annotated with @Any"
        );
    }

    private static String fieldNames(List<FieldMetadata> javaFields) {
        return javaFields.stream()
                .map(field -> "'" + field.getField().getName() + "'")
                .sorted()
                .collect(Collectors.joining(", "));
    }

    private static void reportDuplicatePayloadTypeUrls(
            MessageMetadata javaMessage,
            List<FieldMetadata> javaFields,
            List<String> mismatches
    ) {
        String repeatedPayloads = duplicatePayloadFields(javaFields).entrySet()
                .stream()
                .map(entry -> entry.getKey() + " for fields " + fieldNames(entry.getValue()))
                .collect(Collectors.joining("; "));
        if (repeatedPayloads.isEmpty()) {
            return;
        }
        mismatches.add(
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
}
