package com.gerardnantel.grpc.message;

import java.io.InputStream;

import com.google.protobuf.ExtensionRegistryLite;
import io.grpc.MethodDescriptor;

import com.gerardnantel.grpc.ProtoMessageLite;
import com.gerardnantel.grpc.ProtoInputStream;

public class MessageMarshaller<T> implements MethodDescriptor.Marshaller<T> {
    private final MessageParser<T> parser;
    private final MessageWriter<T> writer;

    // TODO: Provide a way to pass the extension registry
    private static final ExtensionRegistryLite EMPTY_REGISTRY =
            ExtensionRegistryLite.getEmptyRegistry();

    MessageMarshaller(MessageParser<T> parser, MessageWriter<T> writer) {
        this.parser = parser;
        this.writer = writer;
    }

    @Override
    public InputStream stream(T value) {
        return new ProtoInputStream<>(writer, value);
    }

    @Override
    public T parse(InputStream stream) {
        try {
            ProtoMessageLite<T> messageLite = parser.parseFrom(stream, EMPTY_REGISTRY);
            return messageLite.getParsedInstance();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
