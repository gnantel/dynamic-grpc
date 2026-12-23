package com.gerardnantel.grpc.message;

import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoUnknownFields;
import com.google.protobuf.UnknownFieldSet;
import org.junit.Test;

/** Verifies invalid unknown-field declarations are diagnosed before a message parser is built. */
@SuppressWarnings("UnusedVariable")
public class UnknownFieldDiscoveryTest {
    @Test
    public void rejectsInvalidDestinationsDuringDiscovery() {
        assertInvalid(WrongType.class, ".fields annotated with @ProtoUnknownFields must have type com.google.protobuf.UnknownFieldSet");
        assertInvalid(MultipleTargets.class, "multiple @ProtoUnknownFields");
        assertInvalid(NumberedTarget.class, "cannot combine @ProtoUnknownFields with @ProtoField");
        assertInvalid(StaticTarget.class, "writable instance field");
        assertInvalid(FinalTarget.class, "writable instance field");
    }

    private static void assertInvalid(Class<?> type, String detail) {
        IllegalArgumentException failure = assertThrows(
                IllegalArgumentException.class,
                () -> new MessageMetadata(type, type, type.getName())
        );
        assertTrue(failure.getMessage(), failure.getMessage().contains(type.getName()));
        assertTrue(failure.getMessage(), failure.getMessage().contains(detail));
    }

    private static class WrongType {
        @ProtoUnknownFields
        private String fields;
    }

    private static class MultipleTargets {
        @ProtoUnknownFields
        private UnknownFieldSet first;
        @ProtoUnknownFields
        private UnknownFieldSet second;
    }

    private static class NumberedTarget {
        @ProtoField(1)
        @ProtoUnknownFields
        private UnknownFieldSet fields;
    }

    private static class StaticTarget {
        @ProtoUnknownFields
        private static UnknownFieldSet fields;
    }

    private static class FinalTarget {
        @ProtoUnknownFields
        private final UnknownFieldSet fields = UnknownFieldSet.getDefaultInstance();
    }
}
