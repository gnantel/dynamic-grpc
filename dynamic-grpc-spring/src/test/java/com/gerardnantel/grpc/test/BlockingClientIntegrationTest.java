package com.gerardnantel.grpc.test;

import static com.gerardnantel.grpc.test.StreamNumber.number;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.gerardnantel.grpc.GrpcClient;
import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.MethodType;
import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.gerardnantel.grpc.test.generated.StreamingGrpc;
import com.gerardnantel.grpc.test.generated.StreamingOuterClass;
import com.google.protobuf.Int32Value;
import com.google.protobuf.StringValue;
import io.grpc.Context;
import io.grpc.ManagedChannel;
import io.grpc.Server;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import io.grpc.stub.ServerCallStreamObserver;
import io.grpc.stub.StreamObserver;
import java.io.IOException;
import java.util.Iterator;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/**
 * A generated server keeps one stream open so a blocking client must deliver its first reply before completion and propagate cancellation.
 */
@Timeout(10)
class BlockingClientIntegrationTest {
    private final CountdownService service = new CountdownService();
    private Server server;
    private ManagedChannel channel;
    private Countdown client;

    @BeforeEach
    void connect() throws IOException {
        String name = InProcessServerBuilder.generateName();
        server = InProcessServerBuilder.forName(name).directExecutor().addService(service).build().start();
        channel = InProcessChannelBuilder.forName(name).directExecutor().build();
        var schema = ProtoSchema.from(StreamingOuterClass.getDescriptor());
        client = new ProtoMapper(schema).createClient(Countdown.class, channel);
    }

    @AfterEach
    void disconnect() {
        channel.shutdownNow();
        server.shutdownNow();
    }

    @Test
    void cancelsAnUnfinishedStreamWithoutClosingTheChannel() throws Exception {
        try (var context = Context.current().withCancellation()) {
            Iterator<StreamResult> replies = context.call(() -> client.countDown(number(1)));
            assertEquals("1", replies.next().value);
        }
        assertTrue(service.cancelled.await(5, TimeUnit.SECONDS));
        assertFalse(client.countDown(number(0)).hasNext());
    }

    @Test
    void deliversBufferedResponsesBeforeTerminalStatus() {
        Iterator<StreamResult> replies = client.countDown(number(-1));
        assertEquals("-1", replies.next().value);
        var failure = assertThrows(StatusRuntimeException.class, replies::hasNext);
        assertEquals(Status.Code.OUT_OF_RANGE, failure.getStatus().getCode());
    }

    @Test
    void consumesAnOrderedStreamWithoutSchema() {
        Countdown independent = new ProtoMapper().createClient(Countdown.class, channel);
        Iterator<StreamResult> replies = independent.countDown(number(2));
        assertEquals("2", replies.next().value);
        assertEquals("1", replies.next().value);
        assertFalse(replies.hasNext());
    }

    @GrpcClient(name = "com.gerardnantel.Streaming")
    private interface Countdown extends ServerStream<StreamNumber, StreamResult> {
    }

    private interface ServerStream<Request, Response> {
        @GrpcMethod(type = MethodType.SERVER_STREAMING)
        Iterator<Response> countDown(Request request);
    }

    private static final class CountdownService extends StreamingGrpc.StreamingImplBase {
        private final CountDownLatch cancelled = new CountDownLatch(1);

        @Override
        public void countDown(Int32Value request, StreamObserver<StringValue> responses) {
            int start = request.getValue();
            if (start == 1) {
                ((ServerCallStreamObserver<StringValue>) responses).setOnCancelHandler(cancelled::countDown);
                responses.onNext(StringValue.of("1"));
                return;
            }
            if (start < 0) {
                responses.onNext(StringValue.of(Integer.toString(start)));
                responses.onError(Status.OUT_OF_RANGE.asRuntimeException());
                return;
            }
            for (int remaining = start; remaining > 0; remaining--) {
                responses.onNext(StringValue.of(Integer.toString(remaining)));
            }
            responses.onCompleted();
        }
    }
}
