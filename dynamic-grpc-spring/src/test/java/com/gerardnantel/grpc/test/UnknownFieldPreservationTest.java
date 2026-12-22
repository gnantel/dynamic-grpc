package com.gerardnantel.grpc.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.gerardnantel.grpc.test.generated.TestMessage;
import com.google.protobuf.Any;
import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.UnknownFieldSet;
import io.grpc.MethodDescriptor;
import io.grpc.stub.StreamObserver;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import org.junit.jupiter.api.Test;

/**
 * Uses the generated sender's schema to verify that a partial Java mapping can forward fields it does not understand, even when a known
 * field changes.
 */
class UnknownFieldPreservationTest {
    private final MethodDescriptor<PartialMessage, PartialMessage> method = bindPartialService();

    @SuppressWarnings("unchecked")
    private static MethodDescriptor<PartialMessage, PartialMessage> bindPartialService() {
        var service = new ProtoMapper().createBindableService(new PartialService()).bindService();
        return (MethodDescriptor<PartialMessage, PartialMessage>) service.getMethods().iterator().next().getMethodDescriptor();
    }

    @Test
    void preservesRepeatedValuesAcrossAnEdit() throws IOException {
        TestMessage request = TestMessage.newBuilder()
                .setInt32Field(1)
                .addStringList("first")
                .addStringList("second")
                .addStringList("first")
                .build();

        PartialMessage parsed = decode(request);
        parsed.number = 42;

        assertEquals(request.toBuilder().setInt32Field(42).build(), encode(parsed));
    }

    private PartialMessage decode(TestMessage request) {
        return method.parseRequest(request.toByteString().newInput());
    }

    private TestMessage encode(PartialMessage response) throws IOException {
        return TestMessage.parseFrom(method.streamResponse(response));
    }

    @Test
    void keepsParentNestedAndPayloadFieldsSeparateFromTheAnyEnvelope() throws IOException {
        TestMessage payload = TestMessage.newBuilder().setStringField("payload").setInt32Field(2).build();
        UnknownFieldSet envelopeOnly = UnknownFieldSet.newBuilder().mergeVarintField(200, 3).build();
        Any envelope = Any.pack(payload).toBuilder().setUnknownFields(envelopeOnly).build();
        TestMessage nested = TestMessage.newBuilder().setStringField("nested").setAnyField(envelope).build();
        TestMessage request = TestMessage.newBuilder().setStringField("parent").setMessageField(nested).build();

        PartialMessage parsed = decode(request);
        parsed.nested.payload.number = 9;

        Any expectedEnvelope = Any.pack(payload.toBuilder().setInt32Field(9).build());
        assertEquals(request.toBuilder().setMessageField(nested.toBuilder().setAnyField(expectedEnvelope)).build(), encode(parsed));
    }

    @Test
    void emptyAndNullUnknownFieldsWriteNothing() throws IOException {
        TestMessage empty = TestMessage.getDefaultInstance();
        decode(TestMessage.newBuilder().setStringField("earlier call").build());
        PartialMessage parsed = decode(empty);

        assertEquals(UnknownFieldSet.getDefaultInstance(), parsed.unknownFields());
        assertEquals(empty, encode(parsed));
        assertEquals(empty, encode(new PartialMessage()));
    }

    @Test
    void rejectsTruncatedUnknownFieldsAndUnmatchedEndGroups() {
        assertMalformed(new byte[] {18, 2, 1});
        assertMalformed(new byte[] {20});
    }

    private void assertMalformed(byte[] bytes) {
        IllegalStateException failure = assertThrows(
                IllegalStateException.class,
                () -> method.parseRequest(new ByteArrayInputStream(bytes))
        );
        assertInstanceOf(InvalidProtocolBufferException.class, failure.getCause());
    }

    @GrpcService(name = "com.gerardnantel.Test")
    private static class PartialService {
        @GrpcMethod(name = "TestUnary")
        @SuppressWarnings("UnusedMethod")
        void forward(PartialMessage request, StreamObserver<PartialMessage> responses) {
            responses.onNext(request);
            responses.onCompleted();
        }
    }
}
