package com.gerardnantel.grpc.message;

import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.AnyPayloadMessage;
import static com.gerardnantel.grpc.message.DescriptorEnumSchemaFixture.enumMappingFile;
import static com.gerardnantel.grpc.message.DescriptorEnumSchemaFixture.AutomaticEnumNameMissingMessage;
import static com.gerardnantel.grpc.message.DescriptorEnumSchemaFixture.BlankEnumOverrideMessage;
import static com.gerardnantel.grpc.message.DescriptorEnumSchemaFixture.MissingEnumOverrideTargetMessage;
import static com.gerardnantel.grpc.message.DescriptorEnumSchemaFixture.enumFileWithMismatchedLaterField;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.NestedMessage;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.compatibleFile;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.field;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.messageField;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorRegressionFixture.SelfReferentialAnyMessage;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorRegressionFixture.incompatibleSelfReferentialAnySchemaFile;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorRegressionFixture.selfReferentialAnyRootFile;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorTestHarness.assertMismatch;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorTestHarness.fixture;
import static com.gerardnantel.grpc.message.RecursiveEnumReplacementFixture.RecursiveNode;
import static com.gerardnantel.grpc.message.RecursiveEnumReplacementFixture.recursiveAliasFile;

import com.google.protobuf.DescriptorProtos.DescriptorProto;
import com.google.protobuf.DescriptorProtos.FieldDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.DescriptorProtos.OneofDescriptorProto;
import org.junit.Test;

/**
 * Verifies recursive compatibility checks between discovered Java messages and programmatic protobuf descriptors.
 */
public class MessageSchemaValidatorTest {
    private static final int COUNT_INDEX = 0;
    private static final int NAMES_INDEX = 1;
    private static final int CHILDREN_INDEX = 2;
    private static final int ANY_INDEX = 5;
    private static final int STATUS_INDEX = 6;

    @Test
    public void acceptsCompatibleRecursiveMessageGraph() throws Exception {
        MessageSchemaValidatorTestHarness.ValidationFixture fixture = fixture(compatibleFile());

        fixture.validator().validate(fixture.javaMessageMetadata(), fixture.protobufMessageDescriptor());
    }

    @Test
    public void reportsMissingFieldsInBothDirections() throws Exception {
        FileDescriptorProto.Builder file = compatibleFile().toBuilder();
        DescriptorProto.Builder allShapesMessage = file.getMessageTypeBuilder(0);
        allShapesMessage.removeField(COUNT_INDEX);
        allShapesMessage.addField(field("unmapped", 99, FieldDescriptorProto.Type.TYPE_STRING));

        assertMismatch(
                file.build(),
                "field 'count' (#1) has no field #1 in protobuf descriptor example.AllShapesMessage",
                "has no field mapped to protobuf descriptor example.AllShapesMessage.unmapped (#99)"
        );
    }

    @Test
    public void reportsScalarAndEnumTypeMismatches() throws Exception {
        FileDescriptorProto.Builder file = compatibleFile().toBuilder();
        DescriptorProto.Builder allShapesMessage = file.getMessageTypeBuilder(0);
        allShapesMessage.setField(COUNT_INDEX, field("count", 1, FieldDescriptorProto.Type.TYPE_STRING));
        allShapesMessage.setField(STATUS_INDEX, field("status", 7, FieldDescriptorProto.Type.TYPE_INT32));

        assertMismatch(
                file.build(),
                "field 'count' (#1) mapped to protobuf descriptor example.AllShapesMessage.count expects protobuf type INT32",
                "field 'status' (#7) mapped to protobuf descriptor example.AllShapesMessage.status expects protobuf type ENUM"
        );
    }

    @Test
    public void acceptsDescriptorEnumNumbersAliasesAndNameOverrides() throws Exception {
        MessageSchemaValidatorTestHarness.ValidationFixture fixture = fixture(
                enumMappingFile(),
                DescriptorEnumMessage.class,
                "example.DescriptorEnumMessage"
        );

        fixture.validator().validate(fixture.javaMessageMetadata(), fixture.protobufMessageDescriptor());
    }

    @Test
    public void acceptsExtraProtobufEnumNumbers() throws Exception {
        FileDescriptorProto.Builder file = enumMappingFile().toBuilder();
        file.getEnumTypeBuilder(0)
                .addValue(
                        com.google.protobuf.DescriptorProtos.EnumValueDescriptorProto.newBuilder()
                                .setName("FOURTH")
                                .setNumber(19)
                );

        MessageSchemaValidatorTestHarness.ValidationFixture fixture = fixture(
                file.build(),
                DescriptorEnumMessage.class,
                "example.DescriptorEnumMessage"
        );
        fixture.validator().validate(fixture.javaMessageMetadata(), fixture.protobufMessageDescriptor());
    }

    @Test
    public void reportsMissingAutomaticEnumNameAndLaterFieldMismatch() throws Exception {
        assertMismatch(
                enumFileWithMismatchedLaterField(
                        "AutomaticEnumNameMissingMessage",
                        "AutomaticNameMissingStatus",
                        "PRESENT"
                ),
                AutomaticEnumNameMissingMessage.class,
                "example.AutomaticEnumNameMissingMessage",
                "constant MISSING maps to missing protobuf enum value example.AutomaticNameMissingStatus.MISSING",
                "field 'later' (#2) mapped to protobuf descriptor example.AutomaticEnumNameMissingMessage.later"
                        + " expects protobuf type INT32 but descriptor type is STRING"
        );
    }

    @Test
    public void reportsBlankEnumNameOverrideAndLaterFieldMismatch() throws Exception {
        assertMismatch(
                enumFileWithMismatchedLaterField(
                        "BlankEnumOverrideMessage",
                        "BlankOverrideStatus",
                        "VALUE"
                ),
                BlankEnumOverrideMessage.class,
                "example.BlankEnumOverrideMessage",
                "constant VALUE has a blank @ProtoEnumName value",
                "field 'later' (#2) mapped to protobuf descriptor example.BlankEnumOverrideMessage.later"
                        + " expects protobuf type INT32 but descriptor type is STRING"
        );
    }

    @Test
    public void reportsMissingEnumOverrideTargetAndLaterFieldMismatch() throws Exception {
        assertMismatch(
                enumFileWithMismatchedLaterField(
                        "MissingEnumOverrideTargetMessage",
                        "MissingOverrideStatus",
                        "VALUE"
                ),
                MissingEnumOverrideTargetMessage.class,
                "example.MissingEnumOverrideTargetMessage",
                "constant VALUE maps to missing protobuf enum value example.MissingOverrideStatus.NOT_PRESENT",
                "field 'later' (#2) mapped to protobuf descriptor example.MissingEnumOverrideTargetMessage.later"
                        + " expects protobuf type INT32 but descriptor type is STRING"
        );
    }

    @Test
    public void reportsListAndMapCardinalityMismatches() throws Exception {
        FileDescriptorProto.Builder file = compatibleFile().toBuilder();
        DescriptorProto.Builder allShapesMessage = file.getMessageTypeBuilder(0);
        allShapesMessage.setField(NAMES_INDEX, field("names", 2, FieldDescriptorProto.Type.TYPE_STRING));
        allShapesMessage.setField(CHILDREN_INDEX, messageField("children", 3, ".example.NestedMessage"));

        assertMismatch(
                file.build(),
                "field 'names' (#2)",
                "expects a repeated non-map field but descriptor cardinality is singular",
                "field 'children' (#3)",
                "expects a protobuf map but descriptor cardinality is singular"
        );
    }

    @Test
    public void reportsMapEntryKeyAndValueMismatches() throws Exception {
        FileDescriptorProto.Builder file = compatibleFile().toBuilder();
        DescriptorProto.Builder entry = file.getMessageTypeBuilder(0).getNestedTypeBuilder(0);
        entry.setField(0, field("key", 1, FieldDescriptorProto.Type.TYPE_INT32));
        entry.setField(1, field("value", 2, FieldDescriptorProto.Type.TYPE_STRING));

        assertMismatch(
                file.build(),
                "Java type com.gerardnantel.grpc.field.MapEntry field 'key' (#1)",
                "expects protobuf type STRING",
                "Java type com.gerardnantel.grpc.field.MapEntry field 'value' (#2)",
                "expects protobuf type MESSAGE"
        );
    }

    @Test
    public void reportsNestedMessageMismatches() throws Exception {
        FileDescriptorProto.Builder file = compatibleFile().toBuilder();
        file.getMessageTypeBuilder(1).setField(0, field("value", 1, FieldDescriptorProto.Type.TYPE_INT32));

        assertMismatch(
                file.build(),
                "Java type " + NestedMessage.class.getName() + " field 'value' (#1)",
                "protobuf descriptor example.NestedMessage.value",
                "expects protobuf type STRING"
        );
    }

    @Test
    public void reportsNestedMessageNameMismatches() throws Exception {
        FileDescriptorProto.Builder file = compatibleFile().toBuilder();
        file.getMessageTypeBuilder(0).setField(3, messageField("child", 4, ".example.Alias"));

        assertMismatch(
                file.build(),
                "field 'child' (#4) targets Java message " + NestedMessage.class.getName(),
                "has protobuf name example.NestedMessage but protobuf descriptor is example.Alias"
        );
    }

    @Test
    public void retainsRecursiveEnumReplacementWhileReportingLaterMismatches() throws Exception {
        assertMismatch(
                recursiveAliasFile(),
                RecursiveNode.class,
                "example.Node",
                "field 'child' (#1) targets Java message " + RecursiveNode.class.getName(),
                "has protobuf name example.Node but protobuf descriptor is example.Alias",
                "field 'later' (#3) mapped to protobuf descriptor example.Alias.later expects protobuf type INT32",
                "field 'later' (#3) mapped to protobuf descriptor example.Node.later expects protobuf type INT32"
        );
    }

    @Test
    public void reportsOneOfNameMismatches() throws Exception {
        FileDescriptorProto.Builder file = compatibleFile().toBuilder();
        file.getMessageTypeBuilder(0).setOneofDecl(0, OneofDescriptorProto.newBuilder().setName("other"));

        assertMismatch(
                file.build(),
                "field 'choice' (#5)",
                "expects membership in oneof 'choice' but descriptor has oneof 'other'"
        );
    }

    @Test
    public void reportsAnyEnvelopeMismatches() throws Exception {
        FileDescriptorProto.Builder file = compatibleFile().toBuilder();
        file.getMessageTypeBuilder(0).setField(ANY_INDEX, messageField("payload", 6, ".example.NestedMessage"));

        assertMismatch(
                file.build(),
                "field 'payload' (#6) annotated with @Any",
                "message type is example.NestedMessage; expected google.protobuf.Any"
        );
    }

    @Test
    public void reportsAnyPayloadMismatches() throws Exception {
        FileDescriptorProto.Builder file = compatibleFile().toBuilder();
        file.getMessageTypeBuilder(2).setField(0, field("id", 1, FieldDescriptorProto.Type.TYPE_STRING));

        assertMismatch(
                file.build(),
                "Java type " + AnyPayloadMessage.class.getName() + " field 'id' (#1)",
                "protobuf descriptor example.AnyPayloadMessage.id",
                "expects protobuf type INT64"
        );
    }

    @Test
    public void reportsMissingAnyPayloadDescriptors() throws Exception {
        FileDescriptorProto.Builder file = compatibleFile().toBuilder();
        file.removeMessageType(2);

        assertMismatch(
                file.build(),
                "field 'payload' (#6) annotated with @Any targets type.googleapis.com/example.AnyPayloadMessage",
                "through protobuf descriptor example.AllShapesMessage.payload",
                "payload is absent from the protobuf schema"
        );
    }

    @Test
    public void reportsSameNamedAnyPayloadMismatchesFromSchema() throws Exception {
        MessageSchemaValidatorTestHarness.ValidationFixture fixture = fixture(
                selfReferentialAnyRootFile(),
                incompatibleSelfReferentialAnySchemaFile(),
                SelfReferentialAnyMessage.class,
                "example.SelfReferentialAnyMessage"
        );

        assertMismatch(
                fixture.validator(),
                fixture.javaMessageMetadata(),
                fixture.protobufMessageDescriptor(),
                "Java type " + SelfReferentialAnyMessage.class.getName() + " field 'payload' (#1)",
                "protobuf descriptor example.SelfReferentialAnyMessage.payload",
                "expects protobuf type MESSAGE"
        );
    }

}
