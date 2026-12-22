package com.gerardnantel.grpc.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.gerardnantel.grpc.test.generated.StreamingGrpc.StreamingBlockingV2Stub;
import com.google.protobuf.Int32Value;
import com.google.protobuf.StringValue;
import io.grpc.stub.BlockingClientCall;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.grpc.test.autoconfigure.AutoConfigureTestGrpcTransport;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.grpc.client.ImportGrpcClients;

/**
 * Calls an annotated Java service through an independently generated client over Spring's in-process transport. Reading between writes
 * distinguishes a live bidirectional exchange from a response buffered until half-close.
 */
@SpringBootTest(classes = {TestConfiguration.class, StreamingService.class}, webEnvironment = SpringBootTest.WebEnvironment.NONE)
@AutoConfigureTestGrpcTransport
@ImportGrpcClients(types = StreamingBlockingV2Stub.class)
class StreamingIntegrationTest {
    @Autowired
    private StreamingBlockingV2Stub client;

    @Test
    void serverStreamsOrderedResponsesAndCompletes() throws Exception {
        BlockingClientCall<?, StringValue> call = client.withDeadlineAfter(5, TimeUnit.SECONDS).countDown(Int32Value.of(3));

        assertEquals(StringValue.of("3"), call.read());
        assertEquals(StringValue.of("2"), call.read());
        assertEquals(StringValue.of("1"), call.read());
        assertNull(call.read());
    }

    @Test
    void clientStreamsRequestsAndReceivesOneTotal() throws Exception {
        BlockingClientCall<Int32Value, StringValue> call = client.withDeadlineAfter(5, TimeUnit.SECONDS).sum();

        assertTrue(call.write(Int32Value.of(4)));
        assertTrue(call.write(Int32Value.of(7)));
        call.halfClose();

        assertEquals(StringValue.of("11"), call.read());
        assertNull(call.read());
    }

    @Test
    void bidirectionalCallRespondsBeforeClientHalfClose() throws Exception {
        BlockingClientCall<Int32Value, StringValue> call = client.withDeadlineAfter(5, TimeUnit.SECONDS).runningSum();

        assertTrue(call.write(Int32Value.of(4)));
        assertEquals(StringValue.of("4"), call.read());
        assertTrue(call.write(Int32Value.of(7)));
        assertEquals(StringValue.of("11"), call.read());
        call.halfClose();
        assertNull(call.read());
    }
}
