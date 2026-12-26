package com.gerardnantel.grpc.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.gerardnantel.grpc.GrpcClient;
import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.MethodType;
import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.gerardnantel.grpc.test.generated.StreamingOuterClass;
import io.grpc.ManagedChannel;
import io.grpc.Server;
import io.grpc.Status;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import io.grpc.stub.ClientCallStreamObserver;
import io.grpc.stub.ClientResponseObserver;
import io.grpc.stub.StreamObserver;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Verifies streaming observer clients against an in-process gRPC server. Direct executors let each test observe replies and terminal events
 * between writes without timing assumptions or sleeps.
 */
class StreamingClientIntegrationTest {
    private Server server;
    private ManagedChannel channel;
    private StreamingContract client;

    @BeforeEach
    void connect() throws IOException {
        String name = InProcessServerBuilder.generateName();
        server = InProcessServerBuilder.forName(name)
                .directExecutor()
                .addService(new ProtoMapper().createBindableService(new StreamingService()))
                .build()
                .start();
        channel = InProcessChannelBuilder.forName(name).directExecutor().build();
        var schema = ProtoSchema.from(StreamingOuterClass.getDescriptor());
        client = new ProtoMapper(schema).createClient(StreamingContract.class, channel);
    }

    @AfterEach
    void disconnect() {
        channel.shutdownNow();
        server.shutdownNow();
    }

    @Test
    void receivesOrderedAndEmptyServerStreams() {
        var responses = new Responses();
        client.countDown(number(3), responses);
        responses.assertCompletedWith("3", "2", "1");

        var empty = new Responses();
        client.countDown(number(0), empty);
        empty.assertCompletedWith();
    }

    @Test
    void reportsServerStatusWithoutCompletingNormally() {
        var responses = new Responses();
        client.countDown(number(-1), responses);
        assertEquals(Status.Code.INVALID_ARGUMENT, responses.error.getCode());
        assertEquals("negative count", responses.error.getDescription());
        assertFalse(responses.completed);
        assertTrue(responses.values.isEmpty());
    }

    @Test
    void receivesOneResponseAfterHalfCloseIncludingEmptyInput() {
        var responses = new Responses();
        var requests = client.sum(responses);
        requests.onNext(number(4));
        requests.onNext(number(7));
        assertTrue(responses.values.isEmpty());
        assertFalse(responses.completed);
        requests.onCompleted();
        responses.assertCompletedWith("11");

        var empty = new Responses();
        client.sum(empty).onCompleted();
        empty.assertCompletedWith("0");
    }

    @Test
    void interleavesIndependentBidirectionalCallsAndCancelsOnlyOne() {
        var totals = new ProtoMapper().createClient(Totals.class, channel);
        var first = new Responses();
        var second = new Responses();
        var left = totals.accumulate(first);
        var right = totals.accumulate(second);
        left.onNext(number(4));
        right.onNext(number(10));
        assertEquals(List.of("4"), first.values);
        assertEquals(List.of("10"), second.values);
        assertFalse(first.completed);

        first.call.cancel("stop first stream", null);
        assertEquals(Status.Code.CANCELLED, first.error.getCode());
        assertFalse(first.completed);
        right.onNext(number(7));
        right.onCompleted();
        second.assertCompletedWith("10", "17");
    }

    private static StreamNumber number(int value) {
        var request = new StreamNumber();
        request.value = value;
        return request;
    }

    @GrpcClient(name = "com.gerardnantel.Streaming")
    private interface Totals {
        @GrpcMethod(name = "RunningSum", type = MethodType.BIDI_STREAMING)
        StreamObserver<StreamNumber> accumulate(StreamObserver<StreamResult> responses);
    }

    private static final class Responses implements ClientResponseObserver<StreamNumber, StreamResult> {
        private final List<String> values = new ArrayList<>();
        private ClientCallStreamObserver<StreamNumber> call;
        private Status error;
        private boolean completed;

        @Override
        public void beforeStart(ClientCallStreamObserver<StreamNumber> requestStream) {
            call = requestStream;
        }

        @Override
        public void onNext(StreamResult response) {
            values.add(response.value);
        }

        @Override
        public void onError(Throwable failure) {
            error = Status.fromThrowable(failure);
        }

        @Override
        public void onCompleted() {
            completed = true;
        }

        private void assertCompletedWith(String... expected) {
            assertNull(error);
            assertTrue(completed);
            assertEquals(List.of(expected), values);
        }
    }
}
