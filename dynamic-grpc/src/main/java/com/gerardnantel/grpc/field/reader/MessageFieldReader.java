package com.gerardnantel.grpc.field.reader;

import com.gerardnantel.grpc.message.ProtoMessageLite;
import com.gerardnantel.grpc.message.MessageParser;
import com.google.protobuf.CodedInputStream;
import com.google.protobuf.ExtensionRegistryLite;
import java.io.IOException;

/**
 * Reads protobuf nested message fields from coded input.
 */
class MessageFieldReader<MessageType> implements IFieldReader<MessageType> {
    private final MessageParser<MessageType> parser;
    private final ExtensionRegistryLite extensionRegistry;

    // TODO: Evaluate need for extension registry
    MessageFieldReader(MessageParser<MessageType> parser, ExtensionRegistryLite extensionRegistry) {
        this.parser = parser;
        this.extensionRegistry = extensionRegistry;
    }

    @Override
    public MessageType read(CodedInputStream input) throws IOException {
        ProtoMessageLite<MessageType> message = input.readMessage(parser, extensionRegistry);
        return message.getParsedInstance();
    }
}
