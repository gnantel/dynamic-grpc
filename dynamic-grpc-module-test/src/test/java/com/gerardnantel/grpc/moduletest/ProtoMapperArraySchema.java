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
 * Builds the protobuf schema used by public repeated-array mapper tests.
 */
final class ProtoMapperArraySchema {
    private ProtoMapperArraySchema() {
    }

    static Descriptor arrayDescriptor() throws Exception {
        return schemaFile().findMessageTypeByName("ArrayShapes");
    }

    private static FileDescriptor schemaFile() throws Exception {
        FileDescriptorProto file = FileDescriptorProto.newBuilder()
                .setName("array-public-path.proto")
                .setPackage("test")
                .addMessageType(arrayShapesDescriptor())
                .addMessageType(nestedDescriptor())
                .addMessageType(stringArrayWrapperDescriptor())
                .addMessageType(genericArrayWrapperDescriptor())
                .addMessageType(genericListWrapperDescriptor())
                .addMessageType(boxDescriptor())
                .addMessageType(genericParentDescriptor())
                .addMessageType(holderDescriptor())
                .addMessageType(fixed64BoxDescriptor())
                .addEnumType(statusDescriptor())
                .addService(serviceDescriptor())
                .build();
        return FileDescriptor.buildFrom(file, new FileDescriptor[0]);
    }

    private static DescriptorProto arrayShapesDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("ArrayShapes")
                .addField(repeatedField("numbers", 1, FieldDescriptorProto.Type.TYPE_INT32))
                .addField(repeatedField("names", 2, FieldDescriptorProto.Type.TYPE_STRING))
                .addField(repeatedTypedField("statuses", 3, FieldDescriptorProto.Type.TYPE_ENUM, ".test.ArrayStatus"))
                .addField(repeatedTypedField("nested", 4, FieldDescriptorProto.Type.TYPE_MESSAGE, ".test.NestedArray"))
                .addField(repeatedField("payloads", 5, FieldDescriptorProto.Type.TYPE_BYTES))
                .addField(repeatedField("unsigned_numbers", 6, FieldDescriptorProto.Type.TYPE_UINT32))
                .addField(messageField("strings", 7, ".test.StringArrayWrapper"))
                .addField(messageField("unsigned_array", 8, ".test.GenericArrayWrapper"))
                .addField(messageField("unsigned_list", 9, ".test.GenericListWrapper"))
                .addField(repeatedTypedField("fixed64_boxes", 10, FieldDescriptorProto.Type.TYPE_MESSAGE, ".test.Box"))
                .addField(messageField("inherited_boxes", 11, ".test.GenericParent"))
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
                .setName("NestedArray")
                .addField(
                        FieldDescriptorProto.newBuilder()
                                .setName("value")
                                .setNumber(1)
                                .setType(FieldDescriptorProto.Type.TYPE_INT32)
                )
                .build();
    }

    private static DescriptorProto stringArrayWrapperDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("StringArrayWrapper")
                .addField(repeatedField("values", 1, FieldDescriptorProto.Type.TYPE_STRING))
                .build();
    }

    private static DescriptorProto genericArrayWrapperDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("GenericArrayWrapper")
                .addField(repeatedField("values", 1, FieldDescriptorProto.Type.TYPE_UINT32))
                .build();
    }

    private static DescriptorProto genericListWrapperDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("GenericListWrapper")
                .addField(repeatedField("values", 1, FieldDescriptorProto.Type.TYPE_UINT32))
                .build();
    }

    private static DescriptorProto boxDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("Box")
                .addField(
                        FieldDescriptorProto.newBuilder()
                                .setName("value")
                                .setNumber(1)
                                .setType(FieldDescriptorProto.Type.TYPE_FIXED64)
                )
                .build();
    }

    private static DescriptorProto genericParentDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("GenericParent")
                .addField(repeatedTypedField("boxes", 1, FieldDescriptorProto.Type.TYPE_MESSAGE, ".test.Fixed64Box"))
                .addField(messageField("single", 2, ".test.Fixed64Box"))
                .addField(repeatedTypedField("fixed_values", 3, FieldDescriptorProto.Type.TYPE_MESSAGE, ".test.Box"))
                .addField(messageField("nested", 4, ".test.Holder"))
                .build();
    }

    private static DescriptorProto holderDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("Holder")
                .addField(messageField("item", 1, ".test.Box"))
                .build();
    }

    private static DescriptorProto fixed64BoxDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("Fixed64Box")
                .addField(
                        FieldDescriptorProto.newBuilder()
                                .setName("value")
                                .setNumber(1)
                                .setType(FieldDescriptorProto.Type.TYPE_FIXED64)
                )
                .build();
    }

    private static EnumDescriptorProto statusDescriptor() {
        return EnumDescriptorProto.newBuilder()
                .setName("ArrayStatus")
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
                .setName("ArrayService")
                .addMethod(
                        MethodDescriptorProto.newBuilder()
                                .setName("Echo")
                                .setInputType(".test.ArrayShapes")
                                .setOutputType(".test.ArrayShapes")
                )
                .build();
    }
}
