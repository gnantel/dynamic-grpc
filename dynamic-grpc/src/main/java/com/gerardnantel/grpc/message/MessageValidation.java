package com.gerardnantel.grpc.message;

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

    boolean startValidatingMessagePair(MessageMetadata javaMessage, Descriptor protobufMessage) {
        return validatedMessagePairs.add(new MessageDescriptorPair(javaMessage.getType(), protobufMessage));
    }

    MessageFieldValidation forField(MessageMetadata javaMessage, FieldMetadata javaField) {
        return new MessageFieldValidation(this, javaMessage, javaField);
    }

    void report(String mismatch) {
        mismatches.add(mismatch);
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
