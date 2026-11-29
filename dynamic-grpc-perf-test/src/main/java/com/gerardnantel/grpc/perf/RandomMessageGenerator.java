package com.gerardnantel.grpc.perf;

import com.gerardnantel.grpc.test.RandomValueGenerator;
import com.gerardnantel.grpc.test.TestMessageFactory;
import com.gerardnantel.grpc.test.generated.TestMessage;
import java.util.Random;

/**
 * Creates randomized generated protobuf messages for client benchmarks.
 */
public class RandomMessageGenerator implements IMessageGenerator<TestMessage> {
    public RandomMessageGenerator(long seed) {
        RandomValueGenerator.setRandom(new Random(seed));
    }

    @Override
    public TestMessage generate() {
        return TestMessageFactory.randomClientMessage();
    }

    @Override
    public TestMessage[] generate(int numMessages) {
        throw new UnsupportedOperationException();
    }
}
