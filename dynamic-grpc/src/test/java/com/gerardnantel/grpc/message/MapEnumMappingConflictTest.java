package com.gerardnantel.grpc.message;

import static com.gerardnantel.grpc.message.MapEnumMappingConflictFixture.CompatibleMapEnumMessage;
import static com.gerardnantel.grpc.message.MapEnumMappingConflictFixture.CompatibleMapService;
import static com.gerardnantel.grpc.message.MapEnumMappingConflictFixture.ConflictingMapService;
import static com.gerardnantel.grpc.message.MapEnumMappingConflictFixture.SharedMapEntryMetadataMessage;
import static com.gerardnantel.grpc.message.MapEnumMappingConflictFixture.schema;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorTestHarness.assertMismatch;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorTestHarness.fixture;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.Descriptors.FileDescriptor;
import io.grpc.BindableService;
import io.grpc.MethodDescriptor;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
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

    @Test
    public void failedServiceValidationDoesNotPolluteMapperRegistries() throws Exception {
        ProtoMapper mapper = new ProtoMapper(protoSchema());
        try {
            mapper.createBindableService(new ConflictingMapService());
            fail("Expected conflicting map enum validation to fail");
        } catch (IllegalArgumentException exception) {
            assertTrue(exception.getMessage(), exception.getMessage().contains("has conflicting protobuf enum mappings"));
        }

        BindableService service = mapper.createBindableService(new CompatibleMapService());
        MethodDescriptor<CompatibleMapEnumMessage, CompatibleMapEnumMessage> method = onlyMethod(service);
        byte[] requestBytes = compatibleMapRequest();
        CompatibleMapEnumMessage parsed = method.getRequestMarshaller().parse(new ByteArrayInputStream(requestBytes));
        byte[] serialized = method.getResponseMarshaller().stream(parsed).readAllBytes();

        assertArrayEquals(requestBytes, serialized);
    }

    private static ProtoSchema protoSchema() throws Exception {
        return ProtoSchema.from(FileDescriptor.buildFrom(schema(true), new FileDescriptor[0]));
    }

    @SuppressWarnings("unchecked")
    private static MethodDescriptor<CompatibleMapEnumMessage, CompatibleMapEnumMessage> onlyMethod(BindableService service) {
        return (MethodDescriptor<CompatibleMapEnumMessage, CompatibleMapEnumMessage>) service
                .bindService()
                .getMethods()
                .iterator()
                .next()
                .getMethodDescriptor();
    }

    private static byte[] compatibleMapRequest() throws Exception {
        ByteArrayOutputStream entryOutput = new ByteArrayOutputStream();
        CodedOutputStream entry = CodedOutputStream.newInstance(entryOutput);
        entry.writeInt32(1, 5);
        entry.writeEnum(2, 1);
        entry.flush();

        ByteArrayOutputStream messageOutput = new ByteArrayOutputStream();
        CodedOutputStream message = CodedOutputStream.newInstance(messageOutput);
        message.writeByteArray(1, entryOutput.toByteArray());
        message.flush();
        return messageOutput.toByteArray();
    }
}
