package com.gerardnantel.grpc.message;

/**
 * Creates message-lite adapters for tests outside the message package.
 */
public final class TestProtoMessageLite {
    private TestProtoMessageLite() {
    }

    public static <T> ProtoMessageLite<T> create(T value) {
        return new ProtoMessageLite<>(value);
    }
}
