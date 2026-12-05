package com.gerardnantel.grpc.test;

import com.gerardnantel.grpc.test.generated.TestGrpc;
import com.gerardnantel.grpc.test.generated.TestMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.grpc.test.autoconfigure.AutoConfigureTestGrpcTransport;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.grpc.client.ImportGrpcClients;

/**
 * Provides the shared Spring gRPC server and client used by mapping integration tests.
 */
@SpringBootTest(
        classes = TestConfiguration.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE
)
@AutoConfigureTestGrpcTransport
@ImportGrpcClients(types = TestGrpc.TestBlockingStub.class)
abstract class SpringGrpcIntegrationTest {
    @Autowired
    private TestGrpc.TestBlockingStub client;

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
