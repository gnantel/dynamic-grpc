package com.gerardnantel.grpc.message;

import static com.gerardnantel.grpc.message.MapEnumMappingConflictFixture.SharedMapEntryMetadataMessage;
import static com.gerardnantel.grpc.message.MapEnumMappingConflictFixture.schema;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorTestHarness.assertMismatch;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorTestHarness.fixture;

import org.junit.Test;

/**
 * Verifies reused synthetic map-entry metadata rejects conflicting enum mappings.
 */
public class MapEnumMappingConflictTest {
    @Test
    public void rejectsConflictingEnumNumbersForReusedMapEntryMetadata() throws Exception {
        assertMismatch(
                schema(true),
                SharedMapEntryMetadataMessage.class,
                "example.MapEnumMessage",
                "Java enum field com.gerardnantel.grpc.field.MapEntry.value has conflicting protobuf enum mappings",
                "example.FirstStatus {UNKNOWN=0, ACTIVE=1; default=UNKNOWN}",
                "example.SecondStatus {UNKNOWN=0, ACTIVE=2; default=UNKNOWN}"
        );
    }

    @Test
    public void acceptsEquivalentEnumNumbersForReusedMapEntryMetadata() throws Exception {
        MessageSchemaValidatorTestHarness.ValidationFixture fixture = fixture(
                schema(false),
                SharedMapEntryMetadataMessage.class,
                "example.MapEnumMessage"
        );

        fixture.validator().validate(fixture.javaMessageMetadata(), fixture.protobufMessageDescriptor());
    }
}
