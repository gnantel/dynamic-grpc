package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.schema.SchemaValidation;
import com.google.protobuf.Descriptors.Descriptor;
import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Set;

/**
 * Holds diagnostics and recursion tracking shared by one message graph validation.
 */
final class MessageValidation {
    private final SchemaValidation diagnostics = new SchemaValidation("Message schema validation failed");
    private final Set<MessageDescriptorPair> validatedMessagePairs = new HashSet<>();

    boolean startValidatingMessagePair(MessageMetadata javaMessage, Descriptor protobufMessage) {
        return validatedMessagePairs.add(new MessageDescriptorPair(javaMessage.getType(), protobufMessage));
    }

    MessageFieldValidation forField(MessageMetadata javaMessage, FieldMetadata javaField) {
        return new MessageFieldValidation(this, javaMessage, javaField);
    }

    void addMismatch(String mismatch) {
        diagnostics.addMismatch(mismatch);
    }

    void throwIfInvalid() {
        diagnostics.throwIfInvalid();
    }

    private record MessageDescriptorPair(Type javaType, Descriptor protobufMessage) {
    }
}
