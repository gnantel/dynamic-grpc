package com.gerardnantel.grpc.field;

import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.ProtoMessageLite;
import com.gerardnantel.grpc.message.MessageParser;
import com.gerardnantel.grpc.message.MessageParserRegistry;
import com.google.protobuf.InvalidProtocolBufferException;

/** Provides access to a protobuf Any value's type URL, encoded bytes, and decoded value. */
@ProtoMessage(url = "google.protobuf.Any")
public class Any {
    @ProtoField(1)
    private String typeUrl;

    @ProtoField(2)
    private byte[] rawBytes;

    private MessageParserRegistry messageParserRegistry;

    public String getTypeUrl() {
        return typeUrl;
    }

    public byte[] getRawBytes() {
        return rawBytes;
    }

    /**
     * Returns the parsed value without runtime type validation.
     *
     * @deprecated use {@link #getValue(Class)} to validate the expected value type
     */
    @Deprecated
    public Object getValue() throws InvalidProtocolBufferException {
        return parseValue();
    }

    private Object parseValue() throws InvalidProtocolBufferException {
        MessageParser<?> messageParser = messageParserRegistry.getForTypeUrl(typeUrl);
        ProtoMessageLite<?> messageLite = messageParser.parseFrom(rawBytes);
        return messageLite.getParsedInstance();
    }

    /**
     * Returns the parsed value after validating its runtime type.
     *
     * @param valueType expected Java value type
     * @param <T> expected Java value type
     * @return parsed value
     * @throws ClassCastException when the parsed value is not assignable to {@code valueType}
     * @throws InvalidProtocolBufferException when the serialized value cannot be parsed
     */
    public <T> T getValue(Class<T> valueType) throws InvalidProtocolBufferException {
        return valueType.cast(parseValue());
    }

    public void setMessageParserRegistry(MessageParserRegistry messageParserRegistry) {
        this.messageParserRegistry = messageParserRegistry;
    }
}
