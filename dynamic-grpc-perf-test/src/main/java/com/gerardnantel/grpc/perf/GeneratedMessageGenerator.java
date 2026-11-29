package com.gerardnantel.grpc.perf;

import com.gerardnantel.grpc.test.generated.TestMessage;

/**
 * Parses generated protobuf messages for performance measurements.
 */
class GeneratedMessageGenerator implements IMessageGenerator<TestMessage> {
    @Override
    public TestMessage generate() throws Exception {
        byte[] bytes = MessageProvider.getMessageBytes();
        return TestMessage.parseFrom(bytes);
    }

    @Override
    public TestMessage[] generate(int numMessages) throws Exception {
        byte[] bytes = MessageProvider.getMessageBytes();
        TestMessage[] messages = new TestMessage[numMessages];
        for (int i = 0; i < numMessages; ++i) {
            messages[i] = TestMessage.parseFrom(bytes);
        }
        return messages;
    }
}
