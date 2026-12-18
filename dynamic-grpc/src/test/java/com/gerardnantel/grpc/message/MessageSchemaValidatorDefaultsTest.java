package com.gerardnantel.grpc.message;

import static com.gerardnantel.grpc.message.MessageSchemaDefaultsFixture.DefaultValuesMessage;
import static com.gerardnantel.grpc.message.MessageSchemaDefaultsFixture.IncompatibleDefaultTypesMessage;
import static com.gerardnantel.grpc.message.MessageSchemaDefaultsFixture.incompatibleFieldTypesFile;
import static com.gerardnantel.grpc.message.MessageSchemaDefaultsFixture.languageDefaultsFile;
import static com.gerardnantel.grpc.message.MessageSchemaDefaultsFixture.nonLanguageDefaultsFile;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorTestHarness.assertMismatch;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorTestHarness.fixture;

import org.junit.Test;

/**
 * Verifies compatibility between explicit protobuf defaults and Java mapping defaults.
 */
public class MessageSchemaValidatorDefaultsTest {
    @Test
    public void reportsEveryNonLanguageDefault() throws Exception {
        assertMismatch(
                nonLanguageDefaultsFile(),
                DefaultValuesMessage.class,
                "example.DefaultValuesMessage",
                "descriptor example.DefaultValuesMessage.int_value declares explicit default 1 but Java mapping uses 0",
                "descriptor example.DefaultValuesMessage.long_value declares explicit default 1 but Java mapping uses 0",
                "descriptor example.DefaultValuesMessage.float_value declares explicit default 1.5 but Java mapping uses 0.0",
                "descriptor example.DefaultValuesMessage.double_value declares explicit default 2.5 but Java mapping uses 0.0",
                "descriptor example.DefaultValuesMessage.bool_value declares explicit default true but Java mapping uses false",
                "descriptor example.DefaultValuesMessage.string_value declares explicit default 'value' but Java mapping uses ''",
                "descriptor example.DefaultValuesMessage.bytes_value declares explicit default bytes [1] but Java mapping uses bytes []",
                "descriptor example.DefaultValuesMessage.enum_value declares explicit default example.DefaultStatus.SECOND",
                "Java mapping uses example.DefaultStatus.FIRST",
                "remove the protobuf default or use the Java mapping default"
        );
    }

    @Test
    public void acceptsExplicitLanguageDefaultsAndMessageFields() throws Exception {
        MessageSchemaValidatorTestHarness.ValidationFixture fixture = fixture(
                languageDefaultsFile(),
                DefaultValuesMessage.class,
                "example.DefaultValuesMessage"
        );

        fixture.validator().validate(fixture.javaMessageMetadata(), fixture.protobufMessageDescriptor());
    }

    @Test
    public void skipsDefaultComparisonForIncompatibleTypesAndValidatesLaterFields() throws Exception {
        assertMismatch(
                incompatibleFieldTypesFile(),
                IncompatibleDefaultTypesMessage.class,
                "example.IncompatibleDefaultTypesMessage",
                "field 'status' (#1) mapped to protobuf descriptor example.IncompatibleDefaultTypesMessage.status"
                        + " expects protobuf type ENUM but descriptor type is STRING",
                "field 'laterValue' (#2) mapped to protobuf descriptor example.IncompatibleDefaultTypesMessage.later_value"
                        + " expects protobuf type INT32 but descriptor type is STRING"
        );
    }
}
