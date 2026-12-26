package com.gerardnantel.grpc.service;

import static com.gerardnantel.grpc.service.ClientBindingAssertions.assertRejected;
import static org.mockito.Mockito.mock;

import com.gerardnantel.grpc.GrpcClient;
import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.MethodType;
import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.gerardnantel.grpc.service.ServiceSchemaValidatorFixture.CompatibleRequest;
import com.gerardnantel.grpc.service.ServiceSchemaValidatorFixture.CompatibleResponse;
import io.grpc.Channel;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import org.junit.Test;

/** Only a concrete CompletableFuture response on an independent unary RPC can use the future adapter. */
public class FutureClientValidationTest {
    private final ProtoMapper mapper = new ProtoMapper();
    private final Channel channel = mock(Channel.class);

    @Test
    public void requiresAConcreteFutureResponse() {
        assertRejected(mapper, channel, RawFuture.class, "CompletableFuture<Response>");
        assertRejected(mapper, channel, WildcardFuture.class, "@ProtoMessage");
        assertRejected(mapper, channel, UnsupportedStage.class, "@ProtoMessage");
    }

    @Test
    public void rejectsStreamingAndSharedFutureMethods() {
        assertRejected(mapper, channel, StreamingFuture.class, "Iterator<Response>");
        assertRejected(mapper, channel, SharedFuture.class, "StreamObserver");
    }

    @GrpcClient
    private interface RawFuture {
        @GrpcMethod
        @SuppressWarnings({"UnusedMethod", "rawtypes"})
        CompletableFuture call(CompatibleRequest request);
    }

    @GrpcClient
    private interface WildcardFuture {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        CompletableFuture<?> call(CompatibleRequest request);
    }

    @GrpcClient
    private interface UnsupportedStage {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        CompletionStage<CompatibleResponse> call(CompatibleRequest request);
    }

    @GrpcClient
    private interface StreamingFuture {
        @GrpcMethod(type = MethodType.SERVER_STREAMING)
        @SuppressWarnings("UnusedMethod")
        CompletableFuture<CompatibleResponse> call(CompatibleRequest request);
    }

    @GrpcService
    private interface SharedFuture {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        CompletableFuture<CompatibleResponse> call(CompatibleRequest request);
    }
}
