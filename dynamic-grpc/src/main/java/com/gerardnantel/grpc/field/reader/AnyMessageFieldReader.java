package com.gerardnantel.grpc.field.reader;

import com.gerardnantel.grpc.ProtoMessageLite;
import com.gerardnantel.grpc.message.MessageParser;
import com.google.protobuf.CodedInputStream;
import com.google.protobuf.ExtensionRegistryLite;
import java.io.IOException;

/**
 * Reads the embedded message payload from a protobuf Any field.
 */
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
