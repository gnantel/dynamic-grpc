package com.gerardnantel.grpc.message;

import static com.gerardnantel.grpc.message.MessageValidationDiagnostics.formatJavaFieldLocation;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.google.protobuf.Descriptors.Descriptor;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Holds diagnostics and recursion tracking shared by one message graph validation.
 */
final class MessageValidation {
    private final List<String> mismatches = new ArrayList<>();
    private final Set<MessageDescriptorPair> validatedMessagePairs = new HashSet<>();

    boolean markMessagePairValidated(MessageMetadata javaMessage, Descriptor protobufMessage) {
        return validatedMessagePairs.add(new MessageDescriptorPair(javaMessage.getType(), protobufMessage));
    }

    void report(String mismatch) {
        mismatches.add(mismatch);
    }

    void reportField(MessageMetadata javaMessage, FieldMetadata javaField, String detail) {
        report(formatJavaFieldLocation(javaMessage, javaField) + " " + detail);
    }

    void throwIfInvalid() {
        if (mismatches.isEmpty()) {
            return;
        }
        throw new IllegalArgumentException("Message schema validation failed:\n - " + String.join("\n - ", mismatches));
    }

    private record MessageDescriptorPair(Type javaType, Descriptor protobufMessage) {
    }
}
