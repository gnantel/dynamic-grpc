package com.gerardnantel.grpc.field.serializer;

import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.UnknownFieldSet;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Objects;

/**
 * Writes retained fields directly into the enclosing message. An UnknownFieldSet already contains each field's tag, so it needs neither a
 * wrapper tag nor a length prefix.
 */
final class UnknownFieldSetSerializer implements IFieldSerializer {
    private final FieldValueReader<UnknownFieldSet> reader;

    UnknownFieldSetSerializer(Field target) {
        reader = new FieldValueReader<>(target, UnknownFieldSet.class);
    }

    @Override
    public <MessageType> void serialize(MessageType message, CodedOutputStream output) throws IOException {
        unknownFields(message).writeTo(output);
    }

    private UnknownFieldSet unknownFields(Object message) {
        return Objects.requireNonNullElse(reader.read(message), UnknownFieldSet.getDefaultInstance());
    }

    @Override
    public <MessageType> int getSerializedSize(MessageType message) {
        return unknownFields(message).getSerializedSize();
    }
}
