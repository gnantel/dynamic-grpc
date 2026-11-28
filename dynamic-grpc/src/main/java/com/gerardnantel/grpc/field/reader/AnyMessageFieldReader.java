package com.gerardnantel.grpc.field.reader;

import java.io.IOException;

import com.google.protobuf.CodedInputStream;
import com.google.protobuf.ExtensionRegistryLite;

import com.gerardnantel.grpc.ProtoMessageLite;
import com.gerardnantel.grpc.message.MessageParser;

public class AnyMessageFieldReader<MessageType> implements IFieldReader<MessageType> {
    private final MessageParser<MessageType> parser;
    private final ExtensionRegistryLite extensionRegistry;

    // TODO: Evaluate need for extension registry
    AnyMessageFieldReader(MessageParser<MessageType> parser, ExtensionRegistryLite extensionRegistry) {
        this.parser = parser;
        this.extensionRegistry = extensionRegistry;
    }

    @Override
    public MessageType read(CodedInputStream input) throws IOException {
        // A message, when it appears in an Any, doesn't need to read the initial size since the size is the size of
        // the entire byte array
        ProtoMessageLite<MessageType> message = parser.parsePartialFrom(input, extensionRegistry);
        return message.getParsedInstance();
    }

    public MessageParser<MessageType> getParser() {
        return parser;
    }
}
