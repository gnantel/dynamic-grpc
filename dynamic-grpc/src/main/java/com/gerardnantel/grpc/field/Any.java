package com.gerardnantel.grpc.field;

import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.ProtoMessageLite;
import com.gerardnantel.grpc.message.MessageParser;
import com.gerardnantel.grpc.message.MessageParserRegistry;
import com.google.protobuf.InvalidProtocolBufferException;

/**
 * Currently unused but allows for programmatic Any access at the cost of an explicit Java message object dependency
 * on the dynamic-grpc library.
 */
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

    @SuppressWarnings("TypeParameterUnusedInFormals")
    public <T> T getValue() throws InvalidProtocolBufferException {
        MessageParser<T> messageParser = messageParserRegistry.getForTypeUrl(typeUrl);
        ProtoMessageLite<T> messageLite = messageParser.parseFrom(rawBytes);
        return messageLite.getParsedInstance();
    }

    public void setMessageParserRegistry(MessageParserRegistry messageParserRegistry) {
        this.messageParserRegistry = messageParserRegistry;
    }
}
