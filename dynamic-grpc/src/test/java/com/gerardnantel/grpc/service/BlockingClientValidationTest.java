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
import java.util.Iterator;
import org.junit.Test;

/** Rejects blocking signatures that cannot represent the declared RPC or cannot be shared with a server. */
public class BlockingClientValidationTest {
    private final ProtoMapper mapper = new ProtoMapper();
    private final Channel channel = mock(Channel.class);

    @Test
    public void rejectsIncompatibleReturnTypesBeforeCallingTheChannel() {
        assertRejected(mapper, channel, UnaryIterator.class, "@ProtoMessage");
        assertRejected(mapper, channel, SingleResponseStream.class, "Iterator<Response>");
        assertRejected(mapper, channel, RawIterator.class, "Iterator<Response>");
        assertRejected(mapper, channel, WildcardIterator.class, "@ProtoMessage");
    }

    @Test
    public void requiresObserverContractsForSharedAndRequestStreamingCalls() {
        assertRejected(mapper, channel, SharedBlocking.class, "StreamObserver");
        assertRejected(mapper, channel, BlockingUpload.class, "StreamObserver");
    }

    @GrpcClient
    private interface UnaryIterator {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        Iterator<CompatibleResponse> call(CompatibleRequest request);
    }

    @GrpcClient
    private interface SingleResponseStream {
        @GrpcMethod(type = MethodType.SERVER_STREAMING)
        @SuppressWarnings("UnusedMethod")
        CompatibleResponse call(CompatibleRequest request);
    }

    @GrpcClient
    private interface RawIterator {
        @GrpcMethod(type = MethodType.SERVER_STREAMING)
        @SuppressWarnings({"UnusedMethod", "rawtypes"})
        Iterator call(CompatibleRequest request);
    }

    @GrpcClient
    private interface WildcardIterator {
        @GrpcMethod(type = MethodType.SERVER_STREAMING)
        @SuppressWarnings("UnusedMethod")
        Iterator<?> call(CompatibleRequest request);
    }

    @GrpcService
    private interface SharedBlocking {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        CompatibleResponse call(CompatibleRequest request);
    }

    @GrpcClient
    private interface BlockingUpload {
        @GrpcMethod(type = MethodType.CLIENT_STREAMING)
        @SuppressWarnings("UnusedMethod")
        CompatibleResponse call(Iterator<CompatibleRequest> requests);
    }
}
