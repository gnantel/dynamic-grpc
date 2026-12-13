package com.gerardnantel.grpc.message;

import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.field;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.messageField;

import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.google.protobuf.DescriptorProtos.DescriptorProto;
import com.google.protobuf.DescriptorProtos.EnumDescriptorProto;
import com.google.protobuf.DescriptorProtos.EnumValueDescriptorProto;
import com.google.protobuf.DescriptorProtos.FieldDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;

/**
 * Provides protobuf defaults and matching Java fields for schema-validation regressions.
 */
final class MessageSchemaDefaultsFixture {
    private MessageSchemaDefaultsFixture() {
    }

    static FileDescriptorProto nonLanguageDefaultsFile() {
        return defaultsFile("1", "1", "1.5", "2.5", "true", "value", "\\001", "SECOND");
    }

    static FileDescriptorProto languageDefaultsFile() {
        return defaultsFile("0", "0", "0", "0", "false", "", "", "FIRST");
    }

    static FileDescriptorProto incompatibleFieldTypesFile() {
        return FileDescriptorProto.newBuilder()
                .setName("incompatible-default-types.proto")
                .setPackage("example")
                .setSyntax("proto2")
                .addMessageType(
                        DescriptorProto.newBuilder()
                                .setName("IncompatibleDefaultTypesMessage")
                                .addField(defaultedField("status", 1, FieldDescriptorProto.Type.TYPE_STRING, "FIRST"))
                                .addField(field("later_value", 2, FieldDescriptorProto.Type.TYPE_STRING))
                )
                .build();
    }

    private static FileDescriptorProto defaultsFile(
            String intDefault,
            String longDefault,
            String floatDefault,
            String doubleDefault,
            String boolDefault,
            String stringDefault,
            String bytesDefault,
            String enumDefault
    ) {
        return FileDescriptorProto.newBuilder()
                .setName("defaults.proto")
                .setPackage("example")
                .setSyntax("proto2")
                .addMessageType(
                        defaultValuesDescriptor(
                                intDefault,
                                longDefault,
                                floatDefault,
                                doubleDefault,
                                boolDefault,
                                stringDefault,
                                bytesDefault,
                                enumDefault
                        )
                )
                .addMessageType(DescriptorProto.newBuilder().setName("DefaultNested"))
                .addEnumType(defaultStatusDescriptor())
                .build();
    }

    private static DescriptorProto defaultValuesDescriptor(
            String intDefault,
            String longDefault,
            String floatDefault,
            String doubleDefault,
            String boolDefault,
            String stringDefault,
            String bytesDefault,
            String enumDefault
    ) {
        return DescriptorProto.newBuilder()
                .setName("DefaultValuesMessage")
                .addField(defaultedField("int_value", 1, FieldDescriptorProto.Type.TYPE_INT32, intDefault))
                .addField(defaultedField("long_value", 2, FieldDescriptorProto.Type.TYPE_INT64, longDefault))
                .addField(defaultedField("float_value", 3, FieldDescriptorProto.Type.TYPE_FLOAT, floatDefault))
                .addField(defaultedField("double_value", 4, FieldDescriptorProto.Type.TYPE_DOUBLE, doubleDefault))
                .addField(defaultedField("bool_value", 5, FieldDescriptorProto.Type.TYPE_BOOL, boolDefault))
                .addField(defaultedField("string_value", 6, FieldDescriptorProto.Type.TYPE_STRING, stringDefault))
                .addField(defaultedField("bytes_value", 7, FieldDescriptorProto.Type.TYPE_BYTES, bytesDefault))
                .addField(defaultedEnumField(enumDefault))
                .addField(messageField("message_value", 9, ".example.DefaultNested"))
                .build();
    }

    private static FieldDescriptorProto defaultedField(
            String name,
            int number,
            FieldDescriptorProto.Type type,
            String defaultValue
    ) {
        return field(name, number, type).toBuilder().setDefaultValue(defaultValue).build();
    }

    private static FieldDescriptorProto defaultedEnumField(String defaultValue) {
        return defaultedField("enum_value", 8, FieldDescriptorProto.Type.TYPE_ENUM, defaultValue)
                .toBuilder()
                .setTypeName(".example.DefaultStatus")
                .build();
    }

    private static EnumDescriptorProto defaultStatusDescriptor() {
        return EnumDescriptorProto.newBuilder()
                .setName("DefaultStatus")
                .addValue(EnumValueDescriptorProto.newBuilder().setName("FIRST").setNumber(0))
                .addValue(EnumValueDescriptorProto.newBuilder().setName("SECOND").setNumber(1))
                .build();
    }

    /** Exercises every protobuf Java default category supported by message mapping. */
    @ProtoMessage(url = "example.DefaultValuesMessage")
    @SuppressWarnings("UnusedVariable")
    static final class DefaultValuesMessage {
        @ProtoField(1)
        private int intValue;

        @ProtoField(2)
        private long longValue;

        @ProtoField(3)
        private float floatValue;

        @ProtoField(4)
        private double doubleValue;

        @ProtoField(5)
        private boolean boolValue;

        @ProtoField(6)
        private String stringValue;

        @ProtoField(7)
        private byte[] bytesValue;

        @ProtoField(8)
        private DefaultStatus enumValue;

        @ProtoField(9)
        private DefaultNested messageValue;
    }

    /** Provides the nested message field used by the defaults fixture. */
    @ProtoMessage(url = "example.DefaultNested")
    static final class DefaultNested {
    }

    private enum DefaultStatus {
        FIRST,
        SECOND
    }

    /** Provides incompatible field types before a later field that must still be validated. */
    @ProtoMessage(url = "example.IncompatibleDefaultTypesMessage")
    @SuppressWarnings("UnusedVariable")
    static final class IncompatibleDefaultTypesMessage {
        @ProtoField(1)
        private DefaultStatus status;

        @ProtoField(2)
        private int laterValue;
    }
}
