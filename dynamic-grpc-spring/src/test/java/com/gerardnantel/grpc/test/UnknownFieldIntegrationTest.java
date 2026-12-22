package com.gerardnantel.grpc.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.gerardnantel.grpc.message.MessageParserRegistry;
import com.gerardnantel.v1.Foov1;
import com.google.protobuf.Any;
import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.UnknownFieldSet;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * A newer client can send fields the echo service does not map. Only the mapped values should survive a round trip, including when the
 * service unpacks an Any inside a nested message.
 */
class UnknownFieldIntegrationTest extends SpringGrpcIntegrationTest {
    @Autowired
    private MessageParserRegistry parsers;

    @Test
    void discardsUnmappedFieldsAtEachDecodedMessageBoundary() {
        UnknownFieldSet extra = UnknownFieldSet.newBuilder().mergeVarintField(200, 42).build();
        Foov1.Foo payload = Foov1.Foo.newBuilder().setIntField(7).build();
        Any envelope = Any.pack(payload.toBuilder().setUnknownFields(extra).build()).toBuilder().setUnknownFields(extra).build();
        var nested = newBuilder().setStringField("nested").setAnyField(envelope).setUnknownFields(extra);

        var response = testUnary(newBuilder().setMessageField(nested).setUnknownFields(extra));

        var expectedNested = newBuilder().setStringField("nested").setAnyField(Any.pack(payload));
        assertEquals(newBuilder().setMessageField(expectedNested).build(), response);
    }

    @Test
    void rejectsTruncatedUnknownValuesAndUnexpectedEndGroups() {
        assertMalformed(new byte[] {(byte) 0xa0, 1, (byte) 0x80});
        assertMalformed(new byte[] {(byte) 0xa4, 1});
    }

    private void assertMalformed(byte[] bytes) {
        var parser = parsers.getForType(TestMessage.class);
        assertThrows(InvalidProtocolBufferException.class, () -> parser.parseFrom(bytes));
    }

    @Test
    void rejectsUnknownValuesThatCrossTheAnyEnvelopeBoundary() {
        assertMalformed(new byte[] {(byte) 0x92, 1, 2, 26, 1, 8, 7});
    }
}
