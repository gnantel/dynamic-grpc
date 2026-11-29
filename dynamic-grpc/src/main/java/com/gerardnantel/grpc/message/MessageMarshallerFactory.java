package com.gerardnantel.grpc.message;

import java.lang.reflect.Type;

/** Creates gRPC marshallers for mapped Java message types. */
public class MessageMarshallerFactory {
    private final MessageParserRegistry messageParserRegistry;
    private final MessageWriterRegistry messageWriterRegistry;

    MessageMarshallerFactory(MessageParserRegistry messageParserRegistry, MessageWriterRegistry messageWriterRegistry) {
        this.messageParserRegistry = messageParserRegistry;
        this.messageWriterRegistry = messageWriterRegistry;
    }

    public <MessageT> MessageMarshaller<MessageT> create(Type messageType) {
        return new MessageMarshaller<>(
                messageParserRegistry.getForType(messageType), messageWriterRegistry.getForType(messageType));
    }
}
