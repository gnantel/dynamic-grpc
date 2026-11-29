package com.gerardnantel.grpc.perf.client;

import com.gerardnantel.grpc.test.generated.TestGrpc;
import com.gerardnantel.grpc.test.generated.TestMessage;

/**
 * Invokes the generated blocking gRPC client used by benchmarks.
 */
class GeneratedClient implements ITestClient<TestMessage> {
    private final TestGrpc.TestBlockingStub client;

    GeneratedClient(TestGrpc.TestBlockingStub client) {
        this.client = client;
    }

    @Override
    public TestMessage testUnary(TestMessage request) {
        return client.testUnary(request);
    }
}
