package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.Any;
import com.gerardnantel.grpc.OneOf;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.google.protobuf.DescriptorProtos.DescriptorProto;
import com.google.protobuf.DescriptorProtos.EnumDescriptorProto;
import com.google.protobuf.DescriptorProtos.EnumValueDescriptorProto;
import com.google.protobuf.DescriptorProtos.FieldDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.DescriptorProtos.MessageOptions;
import com.google.protobuf.DescriptorProtos.OneofDescriptorProto;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Provides annotated Java messages and matching programmatic protobuf descriptors for schema validation tests.
 */
final class MessageSchemaValidatorFixture {
    private MessageSchemaValidatorFixture() {
    }

    static FileDescriptorProto compatibleFile() {
        return FileDescriptorProto.newBuilder()
                .setName("validation.proto")
                .setPackage("example")
                .addDependency("google/protobuf/any.proto")
                .addMessageType(allShapesMessageDescriptor())
                .addMessageType(nestedMessageDescriptor())
                .addMessageType(anyPayloadMessageDescriptor())
                .addMessageType(aliasDescriptor())
                .addEnumType(
                        EnumDescriptorProto.newBuilder()
                                .setName("Status")
                                .addValue(EnumValueDescriptorProto.newBuilder().setName("UNKNOWN").setNumber(0))
                )
                .build();
    }

    private static DescriptorProto allShapesMessageDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("AllShapesMessage")
                .addNestedType(mapEntryDescriptor())
                .addOneofDecl(OneofDescriptorProto.newBuilder().setName("choice"))
                .addField(field("count", 1, FieldDescriptorProto.Type.TYPE_INT32))
                .addField(repeatedField("names", 2, FieldDescriptorProto.Type.TYPE_STRING))
                .addField(repeatedMessageField("children", 3, ".example.AllShapesMessage.ChildrenEntry"))
                .addField(messageField("child", 4, ".example.NestedMessage"))
                .addField(field("choice_value", 5, FieldDescriptorProto.Type.TYPE_INT32).toBuilder().setOneofIndex(0))
                .addField(messageField("payload", 6, ".google.protobuf.Any"))
                .addField(typeField("status", 7, FieldDescriptorProto.Type.TYPE_ENUM, ".example.Status"))
                .addField(messageField("parent", 8, ".example.AllShapesMessage"))
                .build();
    }

    private static DescriptorProto mapEntryDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("ChildrenEntry")
                .setOptions(MessageOptions.newBuilder().setMapEntry(true))
                .addField(field("key", 1, FieldDescriptorProto.Type.TYPE_STRING))
                .addField(messageField("value", 2, ".example.NestedMessage"))
                .build();
    }

    private static DescriptorProto nestedMessageDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("NestedMessage")
                .addField(field("value", 1, FieldDescriptorProto.Type.TYPE_STRING))
                .build();
    }

    private static DescriptorProto anyPayloadMessageDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("AnyPayloadMessage")
                .addField(field("id", 1, FieldDescriptorProto.Type.TYPE_INT64))
                .build();
    }

    private static DescriptorProto aliasDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("Alias")
                .addField(field("value", 1, FieldDescriptorProto.Type.TYPE_STRING))
                .build();
    }

    static FileDescriptorProto unsupportedAnyTargetsFile() {
        return FileDescriptorProto.newBuilder()
                .setName("unsupported-any.proto")
                .setPackage("example")
                .addDependency("google/protobuf/any.proto")
                .addMessageType(
                        DescriptorProto.newBuilder()
                                .setName("UnsupportedAnyTargetsMessage")
                                .addNestedType(mapEntryDescriptor("PayloadsEntry", ".example.AnyPayloadMessage"))
                                .addField(field("scalar", 1, FieldDescriptorProto.Type.TYPE_INT32))
                                .addField(repeatedMessageField("list", 2, ".google.protobuf.Any"))
                                .addField(
                                        repeatedMessageField(
                                                "payloads",
                                                3,
                                                ".example.UnsupportedAnyTargetsMessage.PayloadsEntry"
                                        )
                                )
                                .addField(messageField("set", 4, ".google.protobuf.Any"))
                )
                .addMessageType(anyPayloadMessageDescriptor())
                .build();
    }

    static FileDescriptorProto duplicateFieldsFile(String messageName, String fieldTypeName) {
        DescriptorProto.Builder message = DescriptorProto.newBuilder().setName(messageName);
        if (fieldTypeName == null) {
            message.addField(field("value", 1, FieldDescriptorProto.Type.TYPE_STRING));
        } else {
            message.addField(messageField("value", 1, fieldTypeName));
        }
        return FileDescriptorProto.newBuilder()
                .setName("duplicate-fields.proto")
                .setPackage("example")
                .addDependency("google/protobuf/any.proto")
                .addMessageType(message)
                .addMessageType(anyPayloadMessageDescriptor())
                .addMessageType(secondAnyPayloadMessageDescriptor())
                .build();
    }

    private static DescriptorProto secondAnyPayloadMessageDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("SecondAnyPayloadMessage")
                .addField(field("name", 1, FieldDescriptorProto.Type.TYPE_STRING))
                .build();
    }

    static FieldDescriptorProto field(String name, int number, FieldDescriptorProto.Type type) {
        return typeField(name, number, type, null);
    }

    private static FieldDescriptorProto repeatedField(String name, int number, FieldDescriptorProto.Type type) {
        return field(name, number, type)
                .toBuilder()
                .setLabel(FieldDescriptorProto.Label.LABEL_REPEATED)
                .build();
    }

    static FieldDescriptorProto messageField(String name, int number, String typeName) {
        return typeField(name, number, FieldDescriptorProto.Type.TYPE_MESSAGE, typeName);
    }

    private static FieldDescriptorProto repeatedMessageField(String name, int number, String typeName) {
        return messageField(name, number, typeName)
                .toBuilder()
                .setLabel(FieldDescriptorProto.Label.LABEL_REPEATED)
                .build();
    }

    private static DescriptorProto mapEntryDescriptor(String name, String valueTypeName) {
        return DescriptorProto.newBuilder()
                .setName(name)
                .setOptions(MessageOptions.newBuilder().setMapEntry(true))
                .addField(field("key", 1, FieldDescriptorProto.Type.TYPE_STRING))
                .addField(messageField("value", 2, valueTypeName))
                .build();
    }

    private static FieldDescriptorProto typeField(
            String name,
            int number,
            FieldDescriptorProto.Type type,
            String typeName
    ) {
        FieldDescriptorProto.Builder field = FieldDescriptorProto.newBuilder()
                .setName(name)
                .setNumber(number)
                .setLabel(FieldDescriptorProto.Label.LABEL_OPTIONAL)
                .setType(type);
        if (typeName != null) {
            field.setTypeName(typeName);
        }
        return field.build();
    }

    /** Exercises every message shape validated by the fixture schema. */
    @ProtoMessage(url = "example.AllShapesMessage")
    @SuppressWarnings("UnusedVariable")
    static final class AllShapesMessage {
        @ProtoField(1)
        private int count;

        @ProtoField(2)
        private List<String> names;

        @ProtoField(3)
        private Map<String, NestedMessage> children;

        @ProtoField(4)
        private NestedMessage child;

        @ProtoField(5)
        @OneOf(name = "choice")
        private Integer choice;

        @ProtoField(6)
        @Any
        private AnyPayloadMessage payload;

        @ProtoField(7)
        private Status status;

        @ProtoField(8)
        private AllShapesMessage parent;
    }

    /** Provides a nested mapped message for validation. */
    @ProtoMessage(url = "example.NestedMessage")
    @SuppressWarnings("UnusedVariable")
    static final class NestedMessage {
        @ProtoField(1)
        private String value;
    }

    /** Provides a protobuf {@code Any} payload for validation. */
    @ProtoMessage(url = "example.AnyPayloadMessage")
    @SuppressWarnings("UnusedVariable")
    static final class AnyPayloadMessage {
        @ProtoField(1)
        private long id;
    }

    /** Provides invalid {@code Any} target shapes for validation. */
    @ProtoMessage(url = "example.UnsupportedAnyTargetsMessage")
    @SuppressWarnings("UnusedVariable")
    static final class UnsupportedAnyTargetsMessage {
        @ProtoField(1)
        @Any
        private Integer scalar;

        @ProtoField(2)
        @Any
        private List<AnyPayloadMessage> list;

        @ProtoField(3)
        @Any
        private Map<String, AnyPayloadMessage> payloads;

        @ProtoField(4)
        @Any
        private Set<AnyPayloadMessage> set;
    }

    /** Provides ordinary duplicate protobuf field numbers for validation. */
    @ProtoMessage(url = "example.DuplicateFieldsMessage")
    @SuppressWarnings("UnusedVariable")
    static final class DuplicateFieldsMessage {
        @ProtoField(1)
        private String first;

        @ProtoField(1)
        private String second;
    }

    /** Provides supported polymorphic {@code Any} alternatives sharing one protobuf field number. */
    @ProtoMessage(url = "example.AnyAlternativesMessage")
    @SuppressWarnings("UnusedVariable")
    static final class AnyAlternativesMessage {
        @ProtoField(1)
        @Any
        private AnyPayloadMessage first;

        @ProtoField(1)
        @Any
        private SecondAnyPayloadMessage second;
    }

    /** Provides duplicate {@code Any} alternatives with the same payload type URL. */
    @ProtoMessage(url = "example.DuplicateAnyPayloadMessage")
    @SuppressWarnings("UnusedVariable")
    static final class DuplicateAnyPayloadMessage {
        @ProtoField(1)
        @Any
        private AnyPayloadMessage first;

        @ProtoField(1)
        @Any
        private AnyPayloadMessage second;
    }

    /** Provides another protobuf {@code Any} payload for validation. */
    @ProtoMessage(url = "example.SecondAnyPayloadMessage")
    @SuppressWarnings("UnusedVariable")
    static final class SecondAnyPayloadMessage {
        @ProtoField(1)
        private String name;
    }

    private enum Status {
        UNKNOWN
    }
}
