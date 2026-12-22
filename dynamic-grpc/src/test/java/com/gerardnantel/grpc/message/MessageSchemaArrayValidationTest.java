package com.gerardnantel.grpc.message;

import static com.gerardnantel.grpc.message.MessageSchemaCollectionFixture.IncompatibleArrayFieldMessage;
import static com.gerardnantel.grpc.message.MessageSchemaCollectionFixture.NestedArrayFieldMessage;
import static com.gerardnantel.grpc.message.MessageSchemaCollectionFixture.PrimitiveArrayFieldMessage;
import static com.gerardnantel.grpc.message.MessageSchemaCollectionFixture.ReferenceArrayFieldMessage;
import static com.gerardnantel.grpc.message.MessageSchemaCollectionFixture.arrayFile;
import static com.gerardnantel.grpc.message.MessageSchemaRepeatedAnyFixture.RepeatedAnyArrayMessage;
import static com.gerardnantel.grpc.message.MessageSchemaRepeatedAnyFixture.repeatedAnyFile;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorRegressionFixture.resolvedArrayType;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorRegressionFixture.resolvedBytesFile;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorRegressionFixture.resolvedBytesType;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorRegressionFixture.resolvedCollectionFile;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorTestHarness.assertMismatch;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorTestHarness.fixture;

import com.google.protobuf.DescriptorProtos.FieldDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import org.junit.Test;

/**
 * Verifies schema validation rules specific to Java array mappings.
 */
public class MessageSchemaArrayValidationTest {
    @Test
    public void acceptsPrimitiveAndReferenceArrays() throws Exception {
        validateArrayMapping(
                arrayFile("PrimitiveArrayFieldMessage", FieldDescriptorProto.Type.TYPE_INT32),
                PrimitiveArrayFieldMessage.class,
                "example.PrimitiveArrayFieldMessage"
        );
        validateArrayMapping(
                arrayFile("ReferenceArrayFieldMessage", FieldDescriptorProto.Type.TYPE_STRING),
                ReferenceArrayFieldMessage.class,
                "example.ReferenceArrayFieldMessage"
        );
    }

    private static void validateArrayMapping(FileDescriptorProto file, Class<?> messageType, String protobufName)
            throws Exception {
        MessageSchemaValidatorTestHarness.ValidationFixture fixture = fixture(file, messageType, protobufName);
        fixture.validator().validate(fixture.javaMessageMetadata(), fixture.protobufMessageDescriptor());
    }

    @Test
    public void reportsIncompatibleArrayComponents() throws Exception {
        assertMismatch(
                arrayFile("IncompatibleArrayFieldMessage", FieldDescriptorProto.Type.TYPE_INT32),
                IncompatibleArrayFieldMessage.class,
                "example.IncompatibleArrayFieldMessage",
                "field 'values' (#1) mapped to protobuf descriptor example.IncompatibleArrayFieldMessage.values",
                "expects protobuf type INT64 but descriptor type is INT32"
        );
    }

    @Test
    public void reportsNestedArrays() throws Exception {
        assertMismatch(
                arrayFile("NestedArrayFieldMessage", FieldDescriptorProto.Type.TYPE_INT32),
                NestedArrayFieldMessage.class,
                "example.NestedArrayFieldMessage",
                "field 'values' (#1) has unsupported repeated element type int[]",
                "repeated field elements cannot be collection-valued or nested arrays"
        );
    }

    @Test
    public void reportsRepeatedAnyArrays() throws Exception {
        assertMismatch(
                repeatedAnyFile(),
                RepeatedAnyArrayMessage.class,
                "example.RepeatedAnyArrayMessage",
                "field 'payloads' (#1) annotated with @Any has Java type "
                        + MessageSchemaRepeatedAnyFixture.RepeatedAnyPayload.class.getName() + "[]",
                "@Any requires a singular mapped message payload"
        );
    }

    @Test
    public void reportsSingularGenericFieldsResolvedAsArrays() throws Exception {
        MessageSchemaValidatorTestHarness.ValidationFixture fixture = fixture(
                resolvedCollectionFile(),
                resolvedArrayType(),
                "example.ResolvedCollectionMessage"
        );

        assertMismatch(
                fixture.validator(),
                fixture.javaMessageMetadata(),
                fixture.protobufMessageDescriptor(),
                "field 'value' (#1) resolves to Java array type java.lang.String[]",
                "field metadata is singular",
                "repeated arrays require a declared Java array field"
        );
    }

    @Test
    public void acceptsSingularGenericFieldsResolvedAsBytes() throws Exception {
        MessageSchemaValidatorTestHarness.ValidationFixture fixture = fixture(
                resolvedBytesFile(),
                resolvedBytesType(),
                "example.ResolvedCollectionMessage"
        );

        fixture.validator().validate(fixture.javaMessageMetadata(), fixture.protobufMessageDescriptor());
    }
}
