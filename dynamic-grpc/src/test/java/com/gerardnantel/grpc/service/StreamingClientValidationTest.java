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
import io.grpc.stub.StreamObserver;
import org.junit.Test;

/** Streaming signature and wire-direction errors must fail at binding, without starting a call. */
public class StreamingClientValidationTest {
    private final Channel channel = mock(Channel.class);

    @Test
    public void rejectsInvalidObserverSignatures() {
        var mapper = new ProtoMapper();
        assertRejected(mapper, channel, MissingRequest.class, "StreamObserver");
        assertRejected(mapper, channel, ExtraRequest.class, "StreamObserver");
        assertRejected(mapper, channel, MissingRequestObserver.class, "request observer");
    }

    @Test
    public void distinguishesClientStreamingFromBidirectionalStreaming() throws Exception {
        var mapper = new ProtoMapper(ServiceSchemaValidatorFixture.streamingSchema(true, false));
        assertRejected(mapper, channel, Bidirectional.class, "serverStreaming=false");
    }

    @GrpcService
    private interface MissingRequest {
        @GrpcMethod(type = MethodType.SERVER_STREAMING)
        @SuppressWarnings("UnusedMethod")
        void watch(StreamObserver<CompatibleResponse> responses);
    }

    @GrpcClient
    private interface ExtraRequest {
        @GrpcMethod(type = MethodType.CLIENT_STREAMING)
        @SuppressWarnings("UnusedMethod")
        StreamObserver<CompatibleRequest> upload(CompatibleRequest extra, StreamObserver<CompatibleResponse> responses);
    }

    @GrpcClient
    private interface MissingRequestObserver {
        @GrpcMethod(type = MethodType.BIDI_STREAMING)
        @SuppressWarnings("UnusedMethod")
        void exchange(StreamObserver<CompatibleResponse> responses);
    }

    @GrpcClient(name = "example.Echo")
    private interface Bidirectional {
        @GrpcMethod(type = MethodType.BIDI_STREAMING)
        @SuppressWarnings("UnusedMethod")
        StreamObserver<CompatibleRequest> call(StreamObserver<CompatibleResponse> responses);
    }
}
