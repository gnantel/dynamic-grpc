package com.gerardnantel.grpc.message;

import static com.gerardnantel.grpc.message.MessageSchemaAnyOneOfFixture.OneOfAnyAlternativesMessage;
import static com.gerardnantel.grpc.message.MessageSchemaAnyOneOfFixture.PartialOneOfAnyAlternativesMessage;
import static com.gerardnantel.grpc.message.MessageSchemaAnyOneOfFixture.duplicateAnyOneOfFieldsFile;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.AllShapesMessage;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.AnyAlternativesMessage;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.DuplicateAnyPayloadMessage;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.DuplicateFieldsMessage;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.UnsupportedAnyTargetsMessage;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.compatibleFile;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.duplicateFieldsFile;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.unsupportedAnyTargetsFile;
import static com.gerardnantel.grpc.message.MessageSchemaCollectionFixture.CompatibleCollectionsMessage;
import static com.gerardnantel.grpc.message.MessageSchemaCollectionFixture.IncompatibleCollectionsMessage;
import static com.gerardnantel.grpc.message.MessageSchemaCollectionFixture.collectionFile;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorRegressionFixture.CollectionValuedMapsMessage;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorRegressionFixture.UnsupportedCollectionMessage;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorRegressionFixture.collectionValuedMapsFile;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorRegressionFixture.genericAnyAlternativesFile;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorRegressionFixture.genericAnyListType;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorRegressionFixture.resolvedCollectionFile;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorRegressionFixture.resolvedListType;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorRegressionFixture.resolvedSetType;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorRegressionFixture.unsupportedCollectionFile;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorTestHarness.assertMismatch;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorTestHarness.fixture;

import com.google.protobuf.DescriptorProtos.DescriptorProto;
import com.google.protobuf.DescriptorProtos.FieldDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.DescriptorProtos.OneofDescriptorProto;
import org.junit.Test;

/**
 * Verifies message-level mapping rules that are independent of individual protobuf field types.
 */
public class MessageSchemaValidatorMappingRulesTest {
    private static final int COUNT_INDEX = 0;

    @Test
    public void reportsRootMessageNameMismatches() throws Exception {
        MessageSchemaValidatorTestHarness.ValidationFixture fixture = fixture(compatibleFile());

        assertMismatch(
                fixture.validator(),
                fixture.javaMessageMetadata(),
                fixture.schema().getMessageDescriptor("example.Alias"),
                "Java type " + AllShapesMessage.class.getName() + " has protobuf name example.AllShapesMessage",
                "protobuf descriptor is example.Alias"
        );
    }

    @Test
    public void acceptsProto3OptionalWithoutOneOfAnnotation() throws Exception {
        FileDescriptorProto.Builder file = compatibleFile().toBuilder().setSyntax("proto3");
        DescriptorProto.Builder allShapesMessage = file.getMessageTypeBuilder(0);
        allShapesMessage.addOneofDecl(OneofDescriptorProto.newBuilder().setName("_count"));
        allShapesMessage.getFieldBuilder(COUNT_INDEX).setOneofIndex(1).setProto3Optional(true);

        MessageSchemaValidatorTestHarness.ValidationFixture fixture = fixture(file.build());

        fixture.validator().validate(fixture.javaMessageMetadata(), fixture.protobufMessageDescriptor());
    }

    @Test
    public void reportsProto2RequiredFields() throws Exception {
        FileDescriptorProto.Builder file = compatibleFile().toBuilder().setSyntax("proto2");
        file.getMessageTypeBuilder(0)
                .getFieldBuilder(COUNT_INDEX)
                .setLabel(FieldDescriptorProto.Label.LABEL_REQUIRED);

        assertMismatch(
                file.build(),
                "field 'count' (#1) mapped to required protobuf descriptor example.AllShapesMessage.count",
                "proto2 required fields are unsupported because Java default values may be omitted during serialization"
        );
    }

    @Test
    public void reportsUnsupportedAnyTargetShapes() throws Exception {
        assertMismatch(
                unsupportedAnyTargetsFile(),
                UnsupportedAnyTargetsMessage.class,
                "example.UnsupportedAnyTargetsMessage",
                "field 'scalar' (#1) annotated with @Any has Java type java.lang.Integer",
                "field 'list' (#2) annotated with @Any has Java type java.util.List",
                "field 'payloads' (#3) annotated with @Any has Java type java.util.Map",
                "field 'set' (#4) annotated with @Any has Java type java.util.Set",
                "@Any requires a singular mapped message payload"
        );
    }

    @Test
    public void reportsOrdinaryDuplicateFieldNumbers() throws Exception {
        assertMismatch(
                duplicateFieldsFile("DuplicateFieldsMessage", null),
                DuplicateFieldsMessage.class,
                "example.DuplicateFieldsMessage",
                "maps fields 'first', 'second' to duplicate protobuf field #1",
                "duplicate numbers are supported only when every field is a singular message annotated with @Any"
        );
    }

    @Test
    public void reportsGenericAnyCollectionsInDuplicateAlternatives() throws Exception {
        MessageSchemaValidatorTestHarness.ValidationFixture fixture = fixture(
                genericAnyAlternativesFile(),
                genericAnyListType(),
                "example.GenericAnyAlternatives"
        );

        assertMismatch(
                fixture.validator(),
                fixture.javaMessageMetadata(),
                fixture.protobufMessageDescriptor(),
                "maps fields 'first', 'second' to duplicate protobuf field #1",
                "field 'first' (#1) annotated with @Any has Java type java.util.List<",
                "@Any requires a singular mapped message payload"
        );
    }

    @Test
    public void reportsDuplicateAnyPayloadTypeUrls() throws Exception {
        assertMismatch(
                duplicateFieldsFile("DuplicateAnyPayloadMessage", ".google.protobuf.Any"),
                DuplicateAnyPayloadMessage.class,
                "example.DuplicateAnyPayloadMessage",
                "duplicate protobuf field #1 with repeated @Any payload type URLs",
                "type.googleapis.com/example.AnyPayloadMessage for fields 'first', 'second'",
                "alternatives sharing a protobuf field number must have distinct payload type URLs"
        );
    }

    @Test
    public void reportsUnsupportedCollectionShapes() throws Exception {
        assertMismatch(
                unsupportedCollectionFile(),
                UnsupportedCollectionMessage.class,
                "example.UnsupportedCollectionMessage",
                "field 'value' (#1) has unsupported Java collection type java.util.Collection<java.lang.String>",
                "repeated fields require java.util.List or java.util.Set and maps require java.util.Map"
        );
    }

    @Test
    public void reportsCollectionDeclarationsThatCannotAcceptParserStorage() throws Exception {
        assertMismatch(
                collectionFile("IncompatibleCollectionsMessage"),
                IncompatibleCollectionsMessage.class,
                "example.IncompatibleCollectionsMessage",
                "field 'names' (#1) declares repeated Java type java.util.concurrent.CopyOnWriteArrayList<java.lang.String>",
                "cannot accept parser-created java.util.ArrayList",
                "field 'values' (#2) declares map Java type java.util.concurrent.ConcurrentMap<java.lang.String, java.lang.String>",
                "cannot accept parser-created java.util.HashMap"
        );
    }

    @Test
    public void acceptsCollectionDeclarationsCompatibleWithParserStorage() throws Exception {
        MessageSchemaValidatorTestHarness.ValidationFixture fixture = fixture(
                collectionFile("CompatibleCollectionsMessage"),
                CompatibleCollectionsMessage.class,
                "example.CompatibleCollectionsMessage"
        );

        fixture.validator().validate(fixture.javaMessageMetadata(), fixture.protobufMessageDescriptor());
    }

    @Test
    public void reportsSingularGenericFieldsResolvedAsLists() throws Exception {
        MessageSchemaValidatorTestHarness.ValidationFixture fixture = fixture(
                resolvedCollectionFile(),
                resolvedListType(),
                "example.ResolvedCollectionMessage"
        );

        assertMismatch(
                fixture.validator(),
                fixture.javaMessageMetadata(),
                fixture.protobufMessageDescriptor(),
                "field 'value' (#1) resolves to Java collection type java.util.List<java.lang.String>",
                "field metadata is singular",
                "repeated fields require a declared java.util.List"
        );
    }

    @Test
    public void reportsSingularGenericFieldsResolvedAsSets() throws Exception {
        MessageSchemaValidatorTestHarness.ValidationFixture fixture = fixture(
                resolvedCollectionFile(),
                resolvedSetType(),
                "example.ResolvedCollectionMessage"
        );

        assertMismatch(
                fixture.validator(),
                fixture.javaMessageMetadata(),
                fixture.protobufMessageDescriptor(),
                "field 'value' (#1) resolves to Java collection type java.util.Set<java.lang.String>",
                "field metadata is singular",
                "repeated fields require a declared java.util.List or java.util.Set"
        );
    }

    @Test
    public void reportsCollectionValuedMapComponents() throws Exception {
        assertMismatch(
                collectionValuedMapsFile(),
                CollectionValuedMapsMessage.class,
                "example.CollectionValuedMapsMessage",
                "field 'keys' (#1) has unsupported map key type java.util.List<java.lang.String>",
                "field 'values' (#2) has unsupported map value type java.util.List<java.lang.String>",
                "protobuf map keys and values cannot be collection-valued"
        );
    }

    @Test
    public void acceptsAnyAlternativesWithDuplicateFieldNumbers() throws Exception {
        MessageSchemaValidatorTestHarness.ValidationFixture fixture = fixture(
                duplicateFieldsFile("AnyAlternativesMessage", ".google.protobuf.Any"),
                AnyAlternativesMessage.class,
                "example.AnyAlternativesMessage"
        );

        fixture.validator().validate(fixture.javaMessageMetadata(), fixture.protobufMessageDescriptor());
    }

    @Test
    public void reportsDuplicateAnyAlternativesAllMarkedOneOf() throws Exception {
        assertMismatch(
                duplicateAnyOneOfFieldsFile("OneOfAnyAlternativesMessage"),
                OneOfAnyAlternativesMessage.class,
                "example.OneOfAnyAlternativesMessage",
                "maps @Any alternatives 'first', 'second' to duplicate protobuf field #1",
                "oneof membership applies to 'first', 'second'",
                "duplicate-number @Any alternatives cannot participate in a oneof",
                "map each alternative to a distinct protobuf field number"
        );
    }

    @Test
    public void reportsDuplicateAnyAlternativesPartiallyMarkedOneOf() throws Exception {
        assertMismatch(
                duplicateAnyOneOfFieldsFile("PartialOneOfAnyAlternativesMessage"),
                PartialOneOfAnyAlternativesMessage.class,
                "example.PartialOneOfAnyAlternativesMessage",
                "maps @Any alternatives 'first', 'second' to duplicate protobuf field #1",
                "oneof membership applies to 'first', 'second'",
                "duplicate-number @Any alternatives cannot participate in a oneof",
                "map each alternative to a distinct protobuf field number"
        );
    }

    @Test
    public void rejectsDuplicateAnyAlternativesWhenBothMembershipsAreInferred() throws Exception {
        assertMismatch(
                duplicateAnyOneOfFieldsFile("AnyAlternativesMessage"),
                AnyAlternativesMessage.class,
                "example.AnyAlternativesMessage",
                "duplicate-number @Any alternatives cannot participate in a oneof"
        );
    }
}
