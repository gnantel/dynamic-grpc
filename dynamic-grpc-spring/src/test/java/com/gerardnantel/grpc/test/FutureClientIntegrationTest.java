package com.gerardnantel.grpc.test;

import static com.gerardnantel.grpc.test.StreamNumber.number;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.gerardnantel.grpc.GrpcClient;
import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.google.protobuf.Int32Value;
import com.google.protobuf.StringValue;
import io.grpc.ManagedChannel;
import io.grpc.MethodDescriptor;
import io.grpc.Server;
import io.grpc.ServerServiceDefinition;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import io.grpc.protobuf.ProtoUtils;
import io.grpc.stub.ServerCallStreamObserver;
import io.grpc.stub.ServerCalls;
import io.grpc.stub.StreamObserver;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/** Verifies nonblocking unary completion, failure propagation and cancellation against an in-process server. */
@Timeout(10)
class FutureClientIntegrationTest {
    private final Map<Integer, ServerCallStreamObserver<StringValue>> pending = new HashMap<>();
    private Server server;
    private ManagedChannel channel;
    private NumberClient client;

    @BeforeEach
    void connect() throws IOException {
        String name = InProcessServerBuilder.generateName();
        server = InProcessServerBuilder.forName(name).directExecutor().addService(service()).build().start();
        channel = InProcessChannelBuilder.forName(name).directExecutor().build();
        client = new ProtoMapper().createClient(NumberClient.class, channel);
    }

    private ServerServiceDefinition service() {
        var descriptor = MethodDescriptor.<Int32Value, StringValue>newBuilder()
                .setType(MethodDescriptor.MethodType.UNARY)
                .setFullMethodName("example.Numbers/Format")
                .setRequestMarshaller(ProtoUtils.marshaller(Int32Value.getDefaultInstance()))
                .setResponseMarshaller(ProtoUtils.marshaller(StringValue.getDefaultInstance()))
                .build();
        return ServerServiceDefinition.builder("example.Numbers")
                .addMethod(descriptor, ServerCalls.asyncUnaryCall(this::holdResponse))
                .build();
    }

    private void holdResponse(Int32Value request, StreamObserver<StringValue> responses) {
        pending.put(request.getValue(), (ServerCallStreamObserver<StringValue>) responses);
    }

    @AfterEach
    void disconnect() {
        channel.shutdownNow();
        server.shutdownNow();
    }

    @Test
    void composesBeforeTheReplyAndWaitsForSuccessfulCompletion() throws Exception {
        var result = client.format(number(1));
        var text = result.thenApply(reply -> reply.value);
        assertFalse(result.isDone());
        var reply = pending.get(1);
        reply.onNext(StringValue.of("one"));
        assertFalse(result.isDone());
        reply.onCompleted();
        assertEquals("one", text.get(5, TimeUnit.SECONDS));
        assertFalse(result.cancel(true));
    }

    @Test
    void terminalErrorWinsOverAnEarlierResponse() {
        var result = client.format(number(2));
        var reply = pending.get(2);
        reply.onNext(StringValue.of("not a success"));
        reply.onError(Status.DATA_LOSS.withDescription("incomplete").asRuntimeException());
        assertFailure(result, Status.Code.DATA_LOSS, "incomplete");
    }

    private static void assertFailure(CompletableFuture<StreamResult> result, Status.Code code, String description) {
        var failure = assertThrows(ExecutionException.class, () -> result.get(5, TimeUnit.SECONDS));
        var status = ((StatusRuntimeException) failure.getCause()).getStatus();
        assertEquals(code, status.getCode());
        assertEquals(description, status.getDescription());
        assertFalse(result.isCancelled());
        assertFalse(result.cancel(false));
    }

    @Test
    void preservesRemoteCancellationAsGrpcFailure() {
        var result = client.format(number(3));
        pending.get(3).onError(Status.CANCELLED.withDescription("server stopped").asRuntimeException());
        assertFailure(result, Status.Code.CANCELLED, "server stopped");
    }

    @Test
    void callerCancellationStopsOnlyTheCorrespondingRpc() throws Exception {
        var cancelled = client.format(number(4));
        var other = client.format(number(5));
        var cancelledAtCompletion = cancelled.handle((value, failure) -> pending.get(4).isCancelled());
        assertTrue(cancelled.cancel(false));
        assertTrue(cancelledAtCompletion.get(5, TimeUnit.SECONDS));
        assertTrue(pending.get(4).isCancelled());
        assertThrows(CancellationException.class, cancelled::join);
        assertFalse(pending.get(5).isCancelled());
        pending.get(5).onNext(StringValue.of("five"));
        pending.get(5).onCompleted();
        assertEquals("five", other.get(5, TimeUnit.SECONDS).value);
    }

    @GrpcClient(name = "example.Numbers")
    private interface NumberClient {
        @GrpcMethod
        CompletableFuture<StreamResult> format(StreamNumber request);
    }
}
