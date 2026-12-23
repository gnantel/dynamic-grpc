package com.gerardnantel.grpc.message;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.ProtoUnknownFields;
import com.google.protobuf.UnknownFieldSet;
import org.junit.Test;

/** Verifies how discovery distinguishes an inferred preservation target from explicit selection and unrelated Java state. */
@SuppressWarnings("UnusedVariable")
public class UnknownFieldDiscoveryTest {
    @Test
    public void ignoresIneligibleFieldsAndUnannotatedClasses() {
        assertTrue(UnknownFieldDiscovery.findTarget(NoEligibleTarget.class).isEmpty());
        assertTrue(UnknownFieldDiscovery.findTarget(UnmappedClass.class).isEmpty());
    }

    @Test
    public void explicitSelectionTakesPrecedenceOverInference() throws Exception {
        assertEquals(
                ExplicitSelection.class.getDeclaredField("retained"),
                UnknownFieldDiscovery.findTarget(ExplicitSelection.class).orElseThrow()
        );
    }

    @Test
    public void rejectsInvalidDestinationsDuringDiscovery() {
        assertInvalid(AmbiguousTargets.class, "select one with @ProtoUnknownFields");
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

    @ProtoMessage
    private static class NoEligibleTarget {
        private static UnknownFieldSet shared;
        private final UnknownFieldSet constant = UnknownFieldSet.getDefaultInstance();
        private transient UnknownFieldSet temporary;
        @ProtoField(1)
        private UnknownFieldSet numbered;
    }

    private static class UnmappedClass {
        private UnknownFieldSet fields;
    }

    @ProtoMessage
    private static class ExplicitSelection {
        private UnknownFieldSet other;
        @ProtoUnknownFields
        private UnknownFieldSet retained;
    }

    @ProtoMessage
    private static class AmbiguousTargets {
        private UnknownFieldSet first;
        private UnknownFieldSet second;
    }

    @ProtoMessage
    private static class WrongType {
        private UnknownFieldSet fallback;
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
