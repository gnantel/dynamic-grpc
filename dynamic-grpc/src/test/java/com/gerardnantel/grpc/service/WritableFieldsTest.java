package com.gerardnantel.grpc.service;

import static com.gerardnantel.grpc.service.ServiceSchemaValidatorFixture.compatibleSchema;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.google.protobuf.ByteString;
import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.Int32Value;
import io.grpc.Channel;
import io.grpc.MethodDescriptor;
import io.grpc.stub.StreamObserver;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;
import org.junit.Test;

/** Exercises field assignment through bound RPC marshallers, including types first registered in the opposite direction. */
public class WritableFieldsTest {
    private final Channel channel = mock(Channel.class);

    @Test
    public void rejectsFinalFieldsOnlyWhenDecodingWithOrWithoutSchema() throws Exception {
        assertDirectionalBinding(new ProtoMapper());
        assertDirectionalBinding(new ProtoMapper(compatibleSchema()));
    }

    private void assertDirectionalBinding(ProtoMapper mapper) throws Exception {
        mapper.createClient(FinalRequestService.class, channel);
        assertRejected(() -> bind(mapper, (FinalRequestService) (request, responses) -> responses.onCompleted()), "final field");

        FinalResponseService server = (request, responses) -> responses.onNext(new FinalResponse());
        MethodDescriptor<Request, FinalResponse> method = bind(mapper, server);
        assertRejected(() -> mapper.createClient(FinalResponseService.class, channel), "final field");

        Request parsed = method.parseRequest(Int32Value.of(7).toByteString().newInput());
        assertEquals(7, parsed.value());
        assertEquals(Int32Value.of(42), Int32Value.parseFrom(method.streamResponse(new FinalResponse())));
    }

    private static void assertRejected(Runnable binding, String detail) {
        var failure = assertThrows(IllegalArgumentException.class, binding::run);
        assertTrue(failure.getMessage(), failure.getMessage().contains(detail));
    }

    @Test
    public void checksNestedDeclarationsInBothDirectionsAndRecovers() throws IOException {
        var mapper = new ProtoMapper();
        assertRejected(() -> mapper.createClient(NestedService.class, channel), "final field");
        NestedService nested = (request, responses) -> responses.onCompleted();
        assertRejected(() -> bind(mapper, nested), "final field");
        ConcurrentMapService concurrent = (request, responses) -> responses.onCompleted();
        assertRejected(() -> bind(mapper, concurrent), "cannot accept parser-created java.util.HashMap");
        assertRejected(() -> mapper.createClient(ConcurrentMapService.class, channel), "cannot accept parser-created java.util.HashMap");
        ContainersService valid = (request, responses) -> responses.onCompleted();
        MethodDescriptor<Containers, Containers> method = bind(mapper, valid);
        assertEquals(Map.of("x", 7, "y", 8, "seed", 1), method.parseRequest(populatedFields()).counts);
    }

    private static InputStream populatedFields() throws IOException {
        var bytes = ByteString.newOutput();
        var output = CodedOutputStream.newInstance(bytes);
        output.writeInt32(1, 7);
        output.writeInt32(1, 8);
        output.writeBytes(2, entry("x", 7));
        output.writeBytes(2, entry("y", 8));
        output.flush();
        return bytes.toByteString().newInput();
    }

    private static ByteString entry(String key, int value) throws IOException {
        var bytes = ByteString.newOutput();
        var output = CodedOutputStream.newInstance(bytes);
        output.writeString(1, key);
        output.writeInt32(2, value);
        output.flush();
        return bytes.toByteString();
    }

    @Test
    public void copiesImmutableInitializersOnFirstMutationAndPreservesMutableIdentity() throws IOException {
        ContainersService service = (request, responses) -> responses.onCompleted();
        MethodDescriptor<Containers, Containers> method = bind(new ProtoMapper(), service);
        Containers parsed = method.parseRequest(populatedFields());
        assertEquals(List.of(10, 7, 8), parsed.values);
        assertEquals(Map.of("x", 7, "y", 8, "seed", 1), parsed.counts);
        parsed.values.add(9);
        parsed.counts.put("z", 9);

        MutableService mutable = (request, responses) -> responses.onCompleted();
        MethodDescriptor<MutableContainers, MutableContainers> mutableMethod = bind(new ProtoMapper(), mutable);
        MutableContainers result = mutableMethod.parseRequest(populatedFields());
        assertSame(result.originalList, result.values);
        assertSame(result.originalMap, result.counts);
        assertEquals(List.of(10, 7, 8), result.values);
        assertEquals(Map.of("x", 7, "y", 8), result.counts);
    }

    @Test
    public void emptyPackedBlockAndAbsentMapLeaveInitializersUntouched() {
        ContainersService service = (request, responses) -> responses.onCompleted();
        MethodDescriptor<Containers, Containers> method = bind(new ProtoMapper(), service);
        Containers parsed = method.parseRequest(new ByteArrayInputStream(new byte[] {10, 0}));
        assertSame(Containers.INITIAL_LIST, parsed.values);
        assertSame(Containers.INITIAL_MAP, parsed.counts);
    }

    @SuppressWarnings("unchecked")
    private static <Input, Output> MethodDescriptor<Input, Output> bind(ProtoMapper mapper, Echo<Input, Output> service) {
        return (MethodDescriptor<Input, Output>) mapper.createBindableService(service)
                .bindService()
                .getMethods()
                .iterator()
                .next()
                .getMethodDescriptor();
    }

    private interface Echo<Input, Output> {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void call(Input request, StreamObserver<Output> responses);
    }

    @GrpcService(name = "example.Echo")
    private interface FinalRequestService extends Echo<FinalRequest, Response> {
    }

    @GrpcService(name = "example.Echo")
    private interface FinalResponseService extends Echo<Request, FinalResponse> {
    }

    @ProtoMessage(url = "example.Request")
    public static class FinalRequest {
        @ProtoField(1)
        final int value = 0;
    }

    @ProtoMessage(url = "example.Response")
    public static class FinalResponse {
        @ProtoField(1)
        final int value = 42;
    }

    @ProtoMessage(url = "example.Request")
    public static class Request {
        @ProtoField(1)
        private int value;

        int value() {
            return value;
        }
    }

    @ProtoMessage(url = "example.Response")
    public static class Response {
        @ProtoField(1)
        int value;
    }

    @GrpcService
    private interface NestedService extends Echo<Nested, Nested> {
    }

    @ProtoMessage
    public static class Nested {
        @ProtoField(1)
        List<FinalCollection> children;
    }

    @ProtoMessage
    public static class FinalCollection {
        @ProtoField(1)
        final List<Integer> values = new ArrayList<>();
    }

    @GrpcService
    private interface ConcurrentMapService extends Echo<ConcurrentCounts, ConcurrentCounts> {
    }

    @ProtoMessage
    public static class ConcurrentCounts {
        @ProtoField(2)
        ConcurrentMap<String, Integer> counts;
    }

    @GrpcService
    private interface ContainersService extends Echo<Containers, Containers> {
    }

    @ProtoMessage
    public static class Containers {
        private static final List<Integer> INITIAL_LIST = List.of(10);
        private static final Map<String, Integer> INITIAL_MAP = Map.of("seed", 1, "x", 0);
        @ProtoField(1)
        List<Integer> values = INITIAL_LIST;
        @ProtoField(2)
        Map<String, Integer> counts = INITIAL_MAP;
    }

    @GrpcService
    private interface MutableService extends Echo<MutableContainers, MutableContainers> {
    }

    @ProtoMessage
    public static class MutableContainers {
        private final List<Integer> originalList = new ArrayList<>(List.of(10));
        private final Map<String, Integer> originalMap = new HashMap<>();
        @ProtoField(1)
        List<Integer> values = originalList;
        @ProtoField(2)
        Map<String, Integer> counts = originalMap;
    }
}
