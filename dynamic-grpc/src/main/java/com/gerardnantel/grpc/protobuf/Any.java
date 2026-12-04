package com.gerardnantel.grpc.protobuf;

import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.message.RegistryBackedAny;
import com.google.protobuf.InvalidProtocolBufferException;

/**
 * Represents a protobuf {@code Any} value decoded by dynamic-grpc.
 *
 * <p>
 * The value exposes its wire type URL and payload bytes as well as typed lazy decoding through {@link #getValue(Class)}. Instances are
 * created while parsing mapped messages; consumers do not construct implementations directly.
 */
@ProtoMessage(url = "google.protobuf.Any")
public abstract sealed class Any permits RegistryBackedAny {
    @ProtoField(1)
    private String typeUrl;

    @ProtoField(2)
    private byte[] rawBytes;

    /**
     * Initializes the base value used by dynamic-grpc's permitted decoded implementation.
     */
    public Any() {
    }

    /**
     * Returns the protobuf type URL identifying the encoded payload.
     *
     * @return payload type URL
     */
    public String getTypeUrl() {
        return typeUrl;
    }

    /**
     * Returns the encoded protobuf payload bytes.
     *
     * <p>
     * The returned array is the value's backing array and is not copied.
     *
     * @return encoded payload bytes
     */
    public byte[] getRawBytes() {
        return rawBytes;
    }

    /**
     * Returns the parsed value after validating its runtime type.
     *
     * <p>
     * The payload type must have been discovered in a service message graph created by the same mapper that decoded this value. Passing
     * {@code valueType} validates the decoded result; it does not register a parser for that class.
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
     * @throws IllegalArgumentException
     *             when no parser is registered for the payload type URL
     * @throws NullPointerException
     *             when {@code valueType} is {@code null}
     */
    public <T> T getValue(Class<T> valueType) throws InvalidProtocolBufferException {
        return valueType.cast(parseValue());
    }

    protected abstract Object parseValue() throws InvalidProtocolBufferException;
}
