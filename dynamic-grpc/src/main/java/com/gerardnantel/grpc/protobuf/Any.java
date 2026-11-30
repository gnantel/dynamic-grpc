package com.gerardnantel.grpc.protobuf;

import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.message.RegistryBackedAny;
import com.google.protobuf.InvalidProtocolBufferException;

/**
 * Provides access to a protobuf Any value's type URL, encoded bytes, and decoded value.
 */
@ProtoMessage(url = "google.protobuf.Any")
public abstract sealed class Any permits RegistryBackedAny {
    @ProtoField(1)
    private String typeUrl;

    @ProtoField(2)
    private byte[] rawBytes;

    public String getTypeUrl() {
        return typeUrl;
    }

    public byte[] getRawBytes() {
        return rawBytes;
    }

    /**
     * Returns the parsed value after validating its runtime type.
     *
     * @param valueType
     *            expected Java value type
     * @param <T>
     *            expected Java value type
     * @return parsed value
     * @throws ClassCastException
     *             when the parsed value is not assignable to {@code valueType}
     * @throws InvalidProtocolBufferException
     *             when the serialized value cannot be parsed
     */
    public <T> T getValue(Class<T> valueType) throws InvalidProtocolBufferException {
        return valueType.cast(parseValue());
    }

    protected abstract Object parseValue() throws InvalidProtocolBufferException;
}
