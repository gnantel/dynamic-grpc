package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;

/**
 * Holds the Java field context for diagnostics within one message graph validation.
 */
final class MessageFieldValidation {
    private final MessageValidation parent;
    private final MessageMetadata javaMessage;
    private final FieldMetadata javaField;

    MessageFieldValidation(MessageValidation parent, MessageMetadata javaMessage, FieldMetadata javaField) {
        this.parent = parent;
        this.javaMessage = javaMessage;
        this.javaField = javaField;
    }

    MessageMetadata javaMessage() {
        return javaMessage;
    }

    FieldMetadata javaField() {
        return javaField;
    }

    MessageFieldValidation withJavaField(FieldMetadata validatedJavaField) {
        return new MessageFieldValidation(parent, javaMessage, validatedJavaField);
    }

    void addMismatch(String detail) {
        parent.addMismatch(location() + " " + detail);
    }

    String location() {
        return "Java type " + javaMessage.getRawType().getName() + " field '" + javaField.getField().getName() + "' (#"
                + javaField.getFieldNumber() + ")";
    }
}
