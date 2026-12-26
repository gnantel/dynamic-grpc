package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.MapStorage;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Decoded fields must accept assignment without relying on an application constructor to supply mutable storage. Reflectively writing a
 * final field can leave ordinary Java reads returning an inlined constant.
 */
final class DecodedMessageValidator {
    private DecodedMessageValidator() {
    }

    static void validate(MessageMetadata message) {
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
        if (field.getDeclaringClass().isRecord()) {
            throw new IllegalArgumentException("Cannot assign mapped record components: " + field);
        }
        if (Modifier.isFinal(field.getModifiers())) {
            throw new IllegalArgumentException("Cannot assign final field " + field);
        }
    }

    private static void validateMap(MessageMetadata message, FieldMetadata field) {
        var mismatch = MapStorage.assignmentMismatch(message.resolveDeclaredFieldType(field));
        if (mismatch.isPresent()) {
            throw new IllegalArgumentException("Java field " + field.getField() + " " + mismatch.get());
        }
    }

}
