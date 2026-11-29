package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.ProtoInputStream;
import com.gerardnantel.grpc.ProtoMessageLite;
import com.google.protobuf.ExtensionRegistryLite;
import io.grpc.MethodDescriptor;
import java.io.InputStream;

/**
 * Marshals mapped Java messages for gRPC transport.
 */
public class MessageMarshaller<T> implements MethodDescriptor.Marshaller<T> {
    private final MessageParser<T> parser;
    private final MessageWriter<T> writer;

    // TODO: Provide a way to pass the extension registry
    private static final ExtensionRegistryLite EMPTY_REGISTRY = ExtensionRegistryLite.getEmptyRegistry();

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
