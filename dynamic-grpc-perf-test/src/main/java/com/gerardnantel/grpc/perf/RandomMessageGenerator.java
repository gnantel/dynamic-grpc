package com.gerardnantel.grpc.perf;

import java.util.Random;

import com.gerardnantel.grpc.test.TestUtils;
import com.gerardnantel.grpc.test.generated.TestMessage;

public class RandomMessageGenerator implements IMessageGenerator<TestMessage> {
    public RandomMessageGenerator(long seed) {
        TestUtils.setRandom(new Random(seed));
    }

    @Override
    public TestMessage generate() {
        return TestUtils.randomClientMessage();
    }

    @Override
    public TestMessage[] generate(int numMessages) {
        throw new UnsupportedOperationException();
    }
}
