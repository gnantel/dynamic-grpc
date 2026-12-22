package com.gerardnantel.grpc.message;

import static com.gerardnantel.grpc.message.MessageSchemaCollectionFixture.ByteArrayEqualityCollectionsMessage;
import static com.gerardnantel.grpc.message.MessageSchemaCollectionFixture.NestedMessageSetElementMessage;
import static com.gerardnantel.grpc.message.MessageSchemaCollectionFixture.NestedSetElementMessage;
import static com.gerardnantel.grpc.message.MessageSchemaCollectionFixture.ParserStorageCompatibleSetsMessage;
import static com.gerardnantel.grpc.message.MessageSchemaCollectionFixture.ParserStorageIncompatibleSetsMessage;
import static com.gerardnantel.grpc.message.MessageSchemaCollectionFixture.incompatibleGenericResolvedSetType;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorTestHarness.assertMismatch;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorTestHarness.fixture;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.protobuf.DescriptorProtos.DescriptorProto;
import com.google.protobuf.DescriptorProtos.FieldDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import org.junit.Test;

/**
 * Verifies schema validation rules specific to Java set mappings.
 */
public class MessageSchemaSetValidationTest {
    @Test
    public void acceptsDeclarationsCompatibleWithParserStorage() throws Exception {
        MessageSchemaValidatorTestHarness.ValidationFixture fixture = fixture(
                repeatedStringsFile("ParserStorageCompatibleSetsMessage", 3),
                ParserStorageCompatibleSetsMessage.class,
                "example.ParserStorageCompatibleSetsMessage"
        );

        fixture.validator().validate(fixture.javaMessageMetadata(), fixture.protobufMessageDescriptor());
    }

    private static FileDescriptorProto repeatedStringsFile(String messageName, int fieldCount) {
        DescriptorProto.Builder message = DescriptorProto.newBuilder().setName(messageName);
        addRepeatedFields(message, "names", fieldCount, FieldDescriptorProto.Type.TYPE_STRING);
        return fileWith(message, "sets.proto");
    }

    private static void addRepeatedFields(
            DescriptorProto.Builder message,
            String fieldName,
            int fieldCount,
            FieldDescriptorProto.Type fieldType
    ) {
        for (int fieldNumber = 1; fieldNumber <= fieldCount; fieldNumber++) {
            message.addField(repeatedField(fieldName, fieldNumber, fieldType));
        }
    }

    private static FieldDescriptorProto repeatedField(
            String fieldName,
            int fieldNumber,
            FieldDescriptorProto.Type fieldType
    ) {
        return FieldDescriptorProto.newBuilder()
                .setName(fieldName + "_" + fieldNumber)
                .setNumber(fieldNumber)
                .setType(fieldType)
                .setLabel(FieldDescriptorProto.Label.LABEL_REPEATED)
                .build();
    }

    private static FileDescriptorProto fileWith(DescriptorProto.Builder message, String fileName) {
        return FileDescriptorProto.newBuilder()
                .setName(fileName)
                .setPackage("example")
                .addMessageType(message)
                .build();
    }

    @Test
    public void reportsDeclarationsThatCannotAcceptParserStorage() throws Exception {
        assertMismatch(
                repeatedStringsFile("ParserStorageIncompatibleSetsMessage", 4),
                ParserStorageIncompatibleSetsMessage.class,
                "example.ParserStorageIncompatibleSetsMessage",
                "field 'sortedNames' (#1) declares repeated Java type java.util.SortedSet<java.lang.String>",
                "field 'concurrentNames' (#2) declares repeated Java type java.util.concurrent.CopyOnWriteArraySet<java.lang.String>",
                "field 'immutableNames' (#3) declares repeated Java type com.google.common.collect.ImmutableSet<java.lang.String>",
                "field 'customNames' (#4) declares repeated Java type "
                        + MessageSchemaCollectionFixture.class.getName() + "$CustomSet<java.lang.String>",
                "cannot accept parser-created java.util.LinkedHashSet",
                "declare a compatible java.util.Set type"
        );
    }

    @Test
    public void reportsIncompatibleResolvedGenericSetDeclarations() throws Exception {
        MessageSchemaValidatorTestHarness.ValidationFixture fixture = fixture(
                repeatedIntegerFile("GenericResolvedSetMessage"),
                incompatibleGenericResolvedSetType(),
                "example.GenericResolvedSetMessage"
        );

        assertMismatch(
                fixture.validator(),
                fixture.javaMessageMetadata(),
                fixture.protobufMessageDescriptor(),
                "field 'values' (#1) declares repeated Java type java.util.SortedSet<java.lang.Integer>",
                "cannot accept parser-created java.util.LinkedHashSet",
                "declare a compatible java.util.Set type"
        );
    }

    private static FileDescriptorProto repeatedIntegerFile(String messageName) {
        DescriptorProto.Builder message = DescriptorProto.newBuilder().setName(messageName);
        addRepeatedFields(message, "values", 1, FieldDescriptorProto.Type.TYPE_INT32);
        return fileWith(message, "generic-resolved-set.proto");
    }

    @Test
    public void reportsNestedSetElements() throws Exception {
        assertMismatch(
                repeatedStringsFile("NestedSetElementMessage", 1),
                NestedSetElementMessage.class,
                "example.NestedSetElementMessage",
                "field 'names' (#1) has unsupported repeated element type java.util.Set<java.lang.String>",
                "repeated field elements cannot be collection-valued or nested arrays"
        );
    }

    @Test
    public void reportsNestedMessageSetsWithoutMissingMetadataNoise() throws Exception {
        MessageSchemaValidatorTestHarness.ValidationFixture fixture = fixture(
                nestedMessageSetFile(),
                NestedMessageSetElementMessage.class,
                "example.NestedMessageSetElementMessage"
        );

        try {
            fixture.validator().validate(fixture.javaMessageMetadata(), fixture.protobufMessageDescriptor());
            fail("Expected message schema validation to fail");
        } catch (IllegalArgumentException exception) {
            assertFalse(exception.getMessage(), exception.getMessage().contains("has no discovered metadata"));
            assertTrue(
                    exception.getMessage(),
                    exception.getMessage()
                            .contains(
                                    "has unsupported repeated element type java.util.Set<"
                                            + MessageSchemaCollectionFixture.NestedRepeatedPayload.class.getName() + ">"
                            )
            );
        }
    }

    private static FileDescriptorProto nestedMessageSetFile() {
        DescriptorProto payload = DescriptorProto.newBuilder()
                .setName("NestedRepeatedPayload")
                .addField(
                        FieldDescriptorProto.newBuilder()
                                .setName("value")
                                .setNumber(1)
                                .setType(FieldDescriptorProto.Type.TYPE_STRING)
                )
                .build();
        DescriptorProto message = DescriptorProto.newBuilder()
                .setName("NestedMessageSetElementMessage")
                .addField(
                        FieldDescriptorProto.newBuilder()
                                .setName("payloads")
                                .setNumber(1)
                                .setType(FieldDescriptorProto.Type.TYPE_MESSAGE)
                                .setTypeName(".example.NestedRepeatedPayload")
                                .setLabel(FieldDescriptorProto.Label.LABEL_REPEATED)
                )
                .build();
        return FileDescriptorProto.newBuilder()
                .setName("nested-message-set.proto")
                .setPackage("example")
                .addMessageType(message)
                .addMessageType(payload)
                .build();
    }

    @Test
    public void rejectsByteArraysThatWouldRetainEqualPayloads() throws Exception {
        assertMismatch(
                repeatedBytesFile(),
                ByteArrayEqualityCollectionsMessage.class,
                "example.ByteArrayEqualityCollectionsMessage",
                "field 'setPayloads' (#1) has unsupported repeated Set element type byte[]",
                "Set<byte[]> cannot collapse equal protobuf bytes values because Java arrays use identity equality",
                "use java.util.List<byte[]> or byte[][]"
        );
    }

    private static FileDescriptorProto repeatedBytesFile() {
        DescriptorProto.Builder message = DescriptorProto.newBuilder().setName("ByteArrayEqualityCollectionsMessage");
        addRepeatedFields(message, "payloads", 3, FieldDescriptorProto.Type.TYPE_BYTES);
        return fileWith(message, "set-bytes.proto");
    }
}
