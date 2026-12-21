package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.google.protobuf.DescriptorProtos.DescriptorProto;
import com.google.protobuf.DescriptorProtos.EnumDescriptorProto;
import com.google.protobuf.DescriptorProtos.EnumValueDescriptorProto;
import com.google.protobuf.DescriptorProtos.FieldDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;

/**
 * Provides recursive descriptor traversal that revisits and replaces enum field metadata.
 */
final class RecursiveEnumReplacementFixture {
    private RecursiveEnumReplacementFixture() {
    }

    static FileDescriptorProto recursiveAliasFile() {
        return FileDescriptorProto.newBuilder()
                .setName("recursive-enum-replacement.proto")
                .setPackage("example")
                .addMessageType(message("Node", ".example.Alias"))
                .addMessageType(message("Alias", ".example.Alias"))
                .addEnumType(
                        EnumDescriptorProto.newBuilder()
                                .setName("Status")
                                .addValue(enumValue("UNKNOWN", 0))
                                .addValue(enumValue("ACTIVE", 7))
                )
                .build();
    }

    private static DescriptorProto message(String name, String childType) {
        return DescriptorProto.newBuilder()
                .setName(name)
                .addField(typedField("child", 1, FieldDescriptorProto.Type.TYPE_MESSAGE, childType))
                .addField(typedField("status", 2, FieldDescriptorProto.Type.TYPE_ENUM, ".example.Status"))
                .addField(field("later", 3, FieldDescriptorProto.Type.TYPE_STRING))
                .build();
    }

    private static FieldDescriptorProto typedField(
            String name,
            int number,
            FieldDescriptorProto.Type type,
            String typeName
    ) {
        return field(name, number, type).toBuilder().setTypeName(typeName).build();
    }

    private static FieldDescriptorProto field(String name, int number, FieldDescriptorProto.Type type) {
        return FieldDescriptorProto.newBuilder().setName(name).setNumber(number).setType(type).build();
    }

    private static EnumValueDescriptorProto enumValue(String name, int number) {
        return EnumValueDescriptorProto.newBuilder().setName(name).setNumber(number).build();
    }

    /** Provides the self-recursive Java message used by the replacement regression. */
    @ProtoMessage(url = "example.Node")
    @SuppressWarnings("UnusedVariable")
    static final class RecursiveNode {
        @ProtoField(1)
        private RecursiveNode child;

        @ProtoField(2)
        private Status status;

        @ProtoField(3)
        private int later;
    }

    private enum Status {
        UNKNOWN,
        ACTIVE
    }
}
