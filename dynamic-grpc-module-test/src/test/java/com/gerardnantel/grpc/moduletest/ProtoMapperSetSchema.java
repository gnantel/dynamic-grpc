package com.gerardnantel.grpc.moduletest;

import com.google.protobuf.DescriptorProtos.DescriptorProto;
import com.google.protobuf.DescriptorProtos.EnumDescriptorProto;
import com.google.protobuf.DescriptorProtos.EnumValueDescriptorProto;
import com.google.protobuf.DescriptorProtos.FieldDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.DescriptorProtos.MethodDescriptorProto;
import com.google.protobuf.DescriptorProtos.ServiceDescriptorProto;
import com.google.protobuf.Descriptors.Descriptor;
import com.google.protobuf.Descriptors.FileDescriptor;

/**
 * Builds the protobuf schema used by public repeated-set mapper tests.
 */
final class ProtoMapperSetSchema {
    private ProtoMapperSetSchema() {
    }

    static Descriptor setDescriptor() throws Exception {
        FileDescriptorProto file = FileDescriptorProto.newBuilder()
                .setName("set-public-path.proto")
                .setPackage("test")
                .addMessageType(setShapesDescriptor())
                .addMessageType(nestedDescriptor())
                .addMessageType(genericSetParentDescriptor())
                .addMessageType(genericSetTypeVariableParentDescriptor())
                .addEnumType(statusDescriptor())
                .addService(serviceDescriptor())
                .build();
        return FileDescriptor.buildFrom(file, new FileDescriptor[0]).findMessageTypeByName("SetShapes");
    }

    private static DescriptorProto setShapesDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("SetShapes")
                .addField(repeatedField("numbers", 1, FieldDescriptorProto.Type.TYPE_INT32))
                .addField(repeatedField("names", 2, FieldDescriptorProto.Type.TYPE_STRING))
                .addField(repeatedTypedField("statuses", 3, FieldDescriptorProto.Type.TYPE_ENUM, ".test.SetStatus"))
                .addField(repeatedTypedField("nested", 4, FieldDescriptorProto.Type.TYPE_MESSAGE, ".test.NestedSet"))
                .addField(messageField("inherited_names", 5, ".test.GenericSetParent"))
                .addField(repeatedField("unsigned_numbers", 6, FieldDescriptorProto.Type.TYPE_UINT32))
                .addField(repeatedField("initialized_hash_names", 7, FieldDescriptorProto.Type.TYPE_STRING))
                .addField(repeatedField("initialized_immutable_names", 8, FieldDescriptorProto.Type.TYPE_STRING))
                .addField(messageField("type_variable_set", 9, ".test.GenericSetTypeVariableParent"))
                .addField(repeatedField("initialized_empty_packed_numbers", 10, FieldDescriptorProto.Type.TYPE_INT32))
                .addField(repeatedField("empty_packed_numbers", 11, FieldDescriptorProto.Type.TYPE_INT32))
                .build();
    }

    private static FieldDescriptorProto repeatedField(String name, int number, FieldDescriptorProto.Type type) {
        return FieldDescriptorProto.newBuilder()
                .setName(name)
                .setNumber(number)
                .setType(type)
                .setLabel(FieldDescriptorProto.Label.LABEL_REPEATED)
                .build();
    }

    private static FieldDescriptorProto repeatedTypedField(
            String name,
            int number,
            FieldDescriptorProto.Type type,
            String typeName
    ) {
        return repeatedField(name, number, type).toBuilder().setTypeName(typeName).build();
    }

    private static FieldDescriptorProto messageField(String name, int number, String typeName) {
        return FieldDescriptorProto.newBuilder()
                .setName(name)
                .setNumber(number)
                .setType(FieldDescriptorProto.Type.TYPE_MESSAGE)
                .setTypeName(typeName)
                .build();
    }

    private static DescriptorProto nestedDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("NestedSet")
                .addField(
                        FieldDescriptorProto.newBuilder()
                                .setName("value")
                                .setNumber(1)
                                .setType(FieldDescriptorProto.Type.TYPE_INT32)
                )
                .build();
    }

    private static DescriptorProto genericSetParentDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("GenericSetParent")
                .addField(repeatedField("values", 1, FieldDescriptorProto.Type.TYPE_STRING))
                .build();
    }

    private static DescriptorProto genericSetTypeVariableParentDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("GenericSetTypeVariableParent")
                .addField(repeatedField("values", 1, FieldDescriptorProto.Type.TYPE_INT32))
                .build();
    }

    private static EnumDescriptorProto statusDescriptor() {
        return EnumDescriptorProto.newBuilder()
                .setName("SetStatus")
                .addValue(enumValue("FIRST", 0))
                .addValue(enumValue("SECOND", 11))
                .addValue(enumValue("THIRD", 7))
                .build();
    }

    private static EnumValueDescriptorProto enumValue(String name, int number) {
        return EnumValueDescriptorProto.newBuilder().setName(name).setNumber(number).build();
    }

    private static ServiceDescriptorProto serviceDescriptor() {
        return ServiceDescriptorProto.newBuilder()
                .setName("SetService")
                .addMethod(
                        MethodDescriptorProto.newBuilder()
                                .setName("Echo")
                                .setInputType(".test.SetShapes")
                                .setOutputType(".test.SetShapes")
                )
                .build();
    }
}
