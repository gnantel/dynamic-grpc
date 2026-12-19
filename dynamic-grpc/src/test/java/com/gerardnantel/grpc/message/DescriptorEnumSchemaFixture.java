package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.ProtoEnumName;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.google.protobuf.DescriptorProtos.DescriptorProto;
import com.google.protobuf.DescriptorProtos.EnumDescriptorProto;
import com.google.protobuf.DescriptorProtos.EnumOptions;
import com.google.protobuf.DescriptorProtos.EnumValueDescriptorProto;
import com.google.protobuf.DescriptorProtos.FieldDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;

/**
 * Provides descriptor-backed enum fixtures for schema validation tests.
 */
final class DescriptorEnumSchemaFixture {
    private DescriptorEnumSchemaFixture() {
    }

    static FileDescriptorProto enumMappingFile() {
        return FileDescriptorProto.newBuilder()
                .setName("enum-validation.proto")
                .setPackage("example")
                .addMessageType(
                        DescriptorProto.newBuilder()
                                .setName("DescriptorEnumMessage")
                                .addField(
                                        FieldDescriptorProto.newBuilder()
                                                .setName("status")
                                                .setNumber(1)
                                                .setLabel(FieldDescriptorProto.Label.LABEL_OPTIONAL)
                                                .setType(FieldDescriptorProto.Type.TYPE_ENUM)
                                                .setTypeName(".example.MappedStatus")
                                )
                )
                .addEnumType(
                        EnumDescriptorProto.newBuilder()
                                .setName("MappedStatus")
                                .setOptions(EnumOptions.newBuilder().setAllowAlias(true))
                                .addValue(enumValue("UNMAPPED_DEFAULT", 0))
                                .addValue(enumValue("FIRST", 1))
                                .addValue(enumValue("SECOND", 11))
                                .addValue(enumValue("THIRD_PROTO", 7))
                                .addValue(enumValue("THIRD_ALIAS", 7))
                )
                .build();
    }

    private static EnumValueDescriptorProto enumValue(String name, int number) {
        return EnumValueDescriptorProto.newBuilder().setName(name).setNumber(number).build();
    }

    static FileDescriptorProto enumFileWithMismatchedLaterField(
            String messageName,
            String enumName,
            String descriptorValueName
    ) {
        return FileDescriptorProto.newBuilder()
                .setName("invalid-enum-validation.proto")
                .setPackage("example")
                .addMessageType(
                        DescriptorProto.newBuilder()
                                .setName(messageName)
                                .addField(enumField("status", 1, ".example." + enumName))
                                .addField(field("later", 2, FieldDescriptorProto.Type.TYPE_STRING))
                )
                .addEnumType(
                        EnumDescriptorProto.newBuilder()
                                .setName(enumName)
                                .addValue(enumValue(descriptorValueName, 0))
                )
                .build();
    }

    private static FieldDescriptorProto enumField(String name, int number, String typeName) {
        return field(name, number, FieldDescriptorProto.Type.TYPE_ENUM).toBuilder().setTypeName(typeName).build();
    }

    private static FieldDescriptorProto field(String name, int number, FieldDescriptorProto.Type type) {
        return FieldDescriptorProto.newBuilder().setName(name).setNumber(number).setType(type).build();
    }

    @ProtoMessage(url = "example.AutomaticEnumNameMissingMessage")
    @SuppressWarnings("UnusedVariable")
    static final class AutomaticEnumNameMissingMessage {
        @ProtoField(1)
        private AutomaticNameMissingStatus status;

        @ProtoField(2)
        private int later;

        private enum AutomaticNameMissingStatus {
            PRESENT,
            MISSING
        }
    }

    @ProtoMessage(url = "example.BlankEnumOverrideMessage")
    @SuppressWarnings("UnusedVariable")
    static final class BlankEnumOverrideMessage {
        @ProtoField(1)
        private BlankOverrideStatus status;

        @ProtoField(2)
        private int later;

        private enum BlankOverrideStatus {
            @ProtoEnumName(" ")
            VALUE
        }
    }

    @ProtoMessage(url = "example.MissingEnumOverrideTargetMessage")
    @SuppressWarnings("UnusedVariable")
    static final class MissingEnumOverrideTargetMessage {
        @ProtoField(1)
        private MissingOverrideStatus status;

        @ProtoField(2)
        private int later;

        private enum MissingOverrideStatus {
            @ProtoEnumName("NOT_PRESENT")
            VALUE
        }
    }

}
