package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Decoding requires a mapping for every record constructor argument and writable fields on ordinary classes. Reflectively writing a final
 * field can leave ordinary Java reads returning an inlined constant.
 */
final class DecodedMessageValidator {
    private DecodedMessageValidator() {
    }

    static void validate(MessageMetadata message) {
        if (message.getRawType().isRecord()) {
            RecordConstructor.validateComponents(message);
        }
        for (FieldMetadata field : message.getFields()) {
            validateWritable(field.getField());
            if (field.isMap()) {
                validateMap(message, field);
            }
        }
    }

    private static void validateWritable(Field field) {
        if (Modifier.isStatic(field.getModifiers())) {
            throw new IllegalArgumentException("Cannot assign static field " + field);
        }
        if (isFinalOrdinaryField(field)) {
            throw new IllegalArgumentException("Cannot assign final field " + field);
        }
    }

    static boolean isFinalOrdinaryField(Field field) {
        return Modifier.isFinal(field.getModifiers()) && isOrdinaryField(field);
    }

    private static boolean isOrdinaryField(Field field) {
        return !field.getDeclaringClass().isRecord();
    }

    private static void validateMap(MessageMetadata message, FieldMetadata field) {
        MapFieldValidator.validateAssignment(message.resolveDeclaredFieldType(field), detail -> {
            throw new IllegalArgumentException("Java field " + field.getField() + " " + detail);
        });
    }
}
