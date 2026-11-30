package com.gerardnantel.grpc.test;

import com.gerardnantel.grpc.test.generated.TestGrpc;
import com.gerardnantel.grpc.test.generated.TestMessage;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Provides the shared Spring gRPC server and client used by mapping integration tests.
 */
@SpringBootTest(
        classes = TestConfiguration.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE
)
abstract class SpringGrpcIntegrationTest {
    private ManagedChannel managedChannel;
    private TestGrpc.TestBlockingStub client;

    @BeforeEach
    public void runBeforeEachTest() {
        managedChannel = ManagedChannelBuilder.forAddress("localhost", 9090).usePlaintext().build();
        client = TestGrpc.newBlockingStub(managedChannel);
    }

    @AfterEach
    public void runAfterEachTest() {
        managedChannel.shutdown();
    }

    TestMessage testUnary() {
        return testUnary(newBuilder());
    }

    TestMessage testUnary(TestMessage.Builder requestBuilder) {
        return client.testUnary(requestBuilder.build());
    }

    static TestMessage.Builder newBuilder() {
        return TestMessage.newBuilder();
    }
}
