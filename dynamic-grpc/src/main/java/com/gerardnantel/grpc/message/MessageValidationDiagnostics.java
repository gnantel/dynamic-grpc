package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;

/**
 * Formats message schema validation locations consistently.
 */
final class MessageValidationDiagnostics {
    private MessageValidationDiagnostics() {
    }

    static String formatJavaFieldLocation(MessageMetadata javaMessage, FieldMetadata javaField) {
        return "Java type " + javaMessage.getRawType().getName() + " field '" + javaField.getField().getName() + "' (#"
                + javaField.getFieldNumber() + ")";
    }
}
