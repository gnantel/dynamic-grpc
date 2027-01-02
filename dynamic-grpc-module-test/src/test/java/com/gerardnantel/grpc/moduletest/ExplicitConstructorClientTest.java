package com.gerardnantel.grpc.moduletest;

import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.gerardnantel.grpc.GrpcClient;
import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.ProtoConstructor;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.mapper.ProtoMapper;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** Verifies explicit constructor validation for top-level and nested client response messages. */
@SuppressWarnings({"UnusedMethod", "UnusedVariable"})
public class ExplicitConstructorClientTest {
    private ManagedChannel channel;

    @Before
    public void createChannel() {
        channel = ManagedChannelBuilder.forAddress("localhost", 1).usePlaintext().build();
    }

    @After
    public void shutdownChannel() {
        channel.shutdownNow();
    }

    @Test
    public void validatesExplicitResponsesAndRecoversAfterFailure() {
        ProtoMapper mapper = new ProtoMapper();
        var failure = assertThrows(
                IllegalArgumentException.class,
                () -> mapper.createClient(InvalidExplicitClient.class, channel)
        );
        assertTrue(failure.getMessage(), failure.getMessage().contains("has no parameter mapped"));

        mapper.createClient(ExplicitConstructorClient.class, channel);
        mapper.createClient(ExplicitConstructorClient.class, channel);
    }

    @GrpcClient
    private interface InvalidExplicitClient {
        @GrpcMethod
        IncompleteExplicitResponse call(ClientRequest request);
    }

    @GrpcClient
    private interface ExplicitConstructorClient {
        @GrpcMethod
        ExplicitEnvelope call(ClientRequest request);
    }

    @ProtoMessage
    private static final class ClientRequest {
        @ProtoField(1)
        private int value;
    }

    @ProtoMessage
    private static final class IncompleteExplicitResponse {
        @ProtoField(1)
        private final int first;
        @ProtoField(2)
        private final int second = 0;

        @ProtoConstructor
        private IncompleteExplicitResponse(@ProtoField(1) int first) {
            this.first = first;
        }
    }

    @ProtoMessage
    private static final class ExplicitEnvelope {
        @ProtoField(1)
        private final ExplicitNestedResponse nested;

        @ProtoConstructor
        private ExplicitEnvelope(@ProtoField(1) ExplicitNestedResponse nested) {
            this.nested = nested;
        }
    }

    @ProtoMessage
    private static final class ExplicitNestedResponse {
        @ProtoField(1)
        private final String value;

        @ProtoConstructor
        private ExplicitNestedResponse(@ProtoField(1) String value) {
            this.value = value;
        }
    }
}
