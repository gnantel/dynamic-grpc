package com.gerardnantel.grpc.service;

import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import com.gerardnantel.grpc.GrpcClient;
import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.MethodType;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.gerardnantel.grpc.protobuf.Any;
import com.gerardnantel.grpc.service.ServiceSchemaValidatorFixture.CompatibleRequest;
import com.gerardnantel.grpc.service.ServiceSchemaValidatorFixture.CompatibleResponse;
import io.grpc.Channel;
import io.grpc.stub.StreamObserver;
import java.util.HashSet;
import org.junit.Test;

/** Client binding must reject unsupported calls locally, before any interaction with the caller's channel. */
public class RpcClientFactoryTest {
    private final ProtoMapper mapper = new ProtoMapper();
    private final Channel channel = mock(Channel.class);

    @Test
    public void objectMethodsUseLocalIdentity() {
        Echo first = mapper.createClient(Echo.class, channel);
        Echo second = mapper.createClient(Echo.class, channel);
        assertNotEquals(first, second);
        assertNotNull(first.toString());
        var clients = new HashSet<Echo>();
        clients.add(first);
        assertTrue(clients.contains(first));
        verifyNoInteractions(channel);
    }

    @Test
    public void rejectsNonInterfacesAndAmbiguousServiceNames() {
        assertRejected(ServiceSchemaValidatorFixture.CompatibleService.class, "interface");
        assertRejected(Runnable.class, "exactly one");
        assertRejected(Mixed.class, "exactly one");
    }

    private void assertRejected(Class<?> type, String detail) {
        var failure = assertThrows(IllegalArgumentException.class, () -> mapper.createClient(type, channel));
        assertTrue(failure.getMessage(), failure.getMessage().contains(detail));
        verifyNoInteractions(channel);
    }

    @Test
    public void rejectsUnsupportedMethodsBeforeRegisteringMessages() {
        assertRejected(Empty.class, "No RPC");
        assertRejected(Unmapped.class, "Missing @GrpcMethod");
        assertRejected(Streaming.class, "unary");
        assertRejected(ExtraArgument.class, "StreamObserver");
        assertRejected(Unresolved.class, "@ProtoMessage");
        assertRejected(InvalidMessage.class, "@ProtoMessage");
        assertRejected(InvalidResponse.class, "no-argument constructor");
        assertNotNull(mapper.createClient(Echo.class, channel));
        verifyNoInteractions(channel);
    }

    @Test
    public void failedResponseBindingDoesNotPoisonSharedRequestRegistration() {
        assertRejected(DuplicateFields.class, "duplicate protobuf field #1");
        assertNotNull(mapper.createClient(Echo.class, channel));
    }

    @Test
    public void rejectsInvalidFieldNumbersBeforePublishingMessageTypes() {
        assertRejected(InvalidNumber.class, "Invalid protobuf field number -1");
        assertNotNull(mapper.createClient(Echo.class, channel));
    }

    @Test
    public void rejectsNestedWildcardsAndNonWritableResponses() {
        assertRejected(WildcardRequest.class, "@ProtoMessage");
        assertRejected(WildcardOwner.class, "@ProtoMessage");
        assertRejected(NestedWildcard.class, "Unresolved client message");
        assertRejected(RecordResponse.class, "record components");
        assertRejected(StaticResponse.class, "static response field");
    }

    @Test
    public void validatesAnyAlternativesAlreadyRegisteredForAServer() {
        DuplicatePayloads server = (request, responses) -> responses.onCompleted();
        mapper.createBindableService(server);
        assertRejected(DuplicatePayloads.class, "repeated @Any payload");
    }

    @Test
    public void checksNestedConstructorsAndAcceptsRecursiveResponsesWithAny() {
        assertRejected(InvalidNestedResponse.class, MissingConstructor.class.getName());
        assertNotNull(mapper.createClient(Echo.class, channel));
    }

    @GrpcClient
    private interface Echo {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void call(CompatibleRequest request, StreamObserver<ConstructibleReply> responses);
    }

    @GrpcClient
    @GrpcService
    private interface Mixed extends Echo {
    }

    @GrpcClient
    private interface Empty {
    }

    @GrpcClient
    private interface Unmapped extends Runnable {
    }

    @GrpcService
    private interface Streaming {
        @GrpcMethod(type = MethodType.SERVER_STREAMING)
        @SuppressWarnings("UnusedMethod")
        void watch(CompatibleRequest request, StreamObserver<CompatibleResponse> responses);
    }

    @GrpcClient
    private interface ExtraArgument {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void call(CompatibleRequest request, StreamObserver<CompatibleResponse> responses, int extra);
    }

    @GrpcClient
    private interface Unresolved<T> {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void call(CompatibleRequest request, StreamObserver<T> responses);
    }

    @GrpcClient
    private interface InvalidMessage {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void call(String request, StreamObserver<CompatibleResponse> responses);
    }

    @GrpcClient
    private interface InvalidResponse {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void call(CompatibleRequest request, StreamObserver<MissingConstructor> responses);
    }

    @ProtoMessage
    private record MissingConstructor(int value) {
    }

    @GrpcClient
    private interface DuplicateFields {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void call(CompatibleRequest request, StreamObserver<DuplicateReply> responses);
    }

    @ProtoMessage
    public static class DuplicateReply {
        @ProtoField(1)
        int first;
        @ProtoField(1)
        int second;
    }

    @GrpcClient
    private interface InvalidNestedResponse {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void call(CompatibleRequest request, StreamObserver<NestedReply> responses);
    }

    @ProtoMessage
    public static class NestedReply {
        @ProtoField(1)
        MissingConstructor child;
    }

    @ProtoMessage
    public static class InvalidNumberReply {
        @ProtoField(-1)
        int value;
    }

    @GrpcClient
    private interface InvalidNumber {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void call(CompatibleRequest request, StreamObserver<InvalidNumberReply> responses);
    }

    @ProtoMessage
    public static class Envelope<T> {
        @ProtoField(1)
        T value;
    }

    @GrpcClient
    private interface WildcardRequest {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void call(Envelope<Envelope<?>> request, StreamObserver<ConstructibleReply> responses);
    }

    @ProtoMessage
    public static class WildcardReply {
        @ProtoField(1)
        Envelope<?> child;
    }

    @GrpcClient
    private interface NestedWildcard {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void call(CompatibleRequest request, StreamObserver<WildcardReply> responses);
    }

    private static class Owner<T> {
        @ProtoMessage
        class Request {
            @ProtoField(1)
            @SuppressWarnings("UnusedVariable")
            T value;
        }
    }

    @GrpcClient
    private interface WildcardOwner {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void call(Owner<?>.Request request, StreamObserver<ConstructibleReply> responses);
    }

    @ProtoMessage
    public record ImmutableReply(@ProtoField(1) int value) {
        public ImmutableReply() {
            this(0);
        }
    }

    @GrpcClient
    private interface RecordResponse {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void call(CompatibleRequest request, StreamObserver<ImmutableReply> responses);
    }

    @ProtoMessage
    public static class AmbiguousRequest {
        @ProtoField(1)
        @com.gerardnantel.grpc.Any
        CompatibleRequest first;
        @ProtoField(1)
        @com.gerardnantel.grpc.Any
        CompatibleRequest second;
    }

    @GrpcService
    private interface DuplicatePayloads {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void call(AmbiguousRequest request, StreamObserver<ConstructibleReply> responses);
    }

    @ProtoMessage
    public static class StaticReply {
        @ProtoField(1)
        public static final int VALUE = 0;
    }

    @GrpcClient
    private interface StaticResponse {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void call(CompatibleRequest request, StreamObserver<StaticReply> responses);
    }

    @ProtoMessage
    public static class ConstructibleReply {
        @ProtoField(1)
        Any payload;
        @ProtoField(2)
        ConstructibleReply next;
    }
}
