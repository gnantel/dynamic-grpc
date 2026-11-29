package com.gerardnantel.grpc.test;

import com.gerardnantel.grpc.ProtoMapperAutoConfiguration;
import com.gerardnantel.grpc.field.FieldConfiguration;
import com.gerardnantel.grpc.message.MessageConfiguration;
import com.gerardnantel.grpc.service.ServiceConfiguration;
import com.gerardnantel.grpc.test.generated.TestGrpc;
import com.gerardnantel.grpc.test.generated.TestMessage;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import net.devh.boot.grpc.server.autoconfigure.GrpcServerAutoConfiguration;
import net.devh.boot.grpc.server.autoconfigure.GrpcServerFactoryAutoConfiguration;
import org.junit.After;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

/** Provides the shared Spring gRPC server and client used by mapping integration tests. */
@RunWith(SpringRunner.class)
@SpringBootTest(
        classes = {
                GrpcServerAutoConfiguration.class,
                GrpcServerFactoryAutoConfiguration.class,
                ProtoMapperAutoConfiguration.class,
                ServiceConfiguration.class,
                MessageConfiguration.class,
                FieldConfiguration.class,
                TestConfiguration.class
        },
        webEnvironment = SpringBootTest.WebEnvironment.NONE)
abstract class SpringGrpcIntegrationTest {
    private ManagedChannel managedChannel;
    private TestGrpc.TestBlockingStub client;

    @Before
    public void runBeforeEachTest() {
        managedChannel = ManagedChannelBuilder.forAddress("localhost", 9090)
                                              .usePlaintext()
                                              .build();
        client = TestGrpc.newBlockingStub(managedChannel);
    }

    @After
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
