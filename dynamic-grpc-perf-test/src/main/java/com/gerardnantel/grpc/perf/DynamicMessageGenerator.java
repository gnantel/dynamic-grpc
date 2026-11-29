package com.gerardnantel.grpc.perf;

import com.gerardnantel.grpc.message.MessageParser;
import com.gerardnantel.grpc.message.MessageParserRegistry;
import com.gerardnantel.grpc.test.TestMessage;

/** Generates dynamically mapped messages for performance measurements. */
class DynamicMessageGenerator implements IMessageGenerator<TestMessage> {
    private final MessageParserRegistry messageParserRegistry;

    DynamicMessageGenerator(MessageParserRegistry messageParserRegistry) {
        this.messageParserRegistry = messageParserRegistry;
    }

    @Override
    public TestMessage generate() throws Exception {
        MessageParser<TestMessage> messageParser = getMessageParser();
        byte[] bytes = MessageProvider.getMessageBytes();
        return messageParser.parseFrom(bytes)
                .getParsedInstance();
    }

    @Override
    public TestMessage[] generate(int numMessages) throws Exception {
        MessageParser<TestMessage> messageParser = getMessageParser();
        byte[] bytes = MessageProvider.getMessageBytes();
        TestMessage[] messages = new TestMessage[numMessages];
        for (int i = 0; i < numMessages; ++i) {
            messages[i] = messageParser.parseFrom(bytes)
                    .getParsedInstance();
        }
        return messages;
    }

    private MessageParser<TestMessage> getMessageParser() {
        return messageParserRegistry.getForType(TestMessage.class);
    }
}
