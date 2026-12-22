package com.gerardnantel.grpc.message;

import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.field;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.messageField;

import com.gerardnantel.grpc.Any;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.google.common.reflect.TypeToken;
import com.google.protobuf.DescriptorProtos.DescriptorProto;
import com.google.protobuf.DescriptorProtos.FieldDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.DescriptorProtos.MessageOptions;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Provides focused Java types and protobuf descriptors for schema-validation regressions.
 */
final class MessageSchemaValidatorRegressionFixture {
    private MessageSchemaValidatorRegressionFixture() {
    }

    static FileDescriptorProto genericAnyAlternativesFile() {
        return FileDescriptorProto.newBuilder()
                .setName("generic-any-alternatives.proto")
                .setPackage("example")
                .addDependency("google/protobuf/any.proto")
                .addMessageType(
                        DescriptorProto.newBuilder()
                                .setName("GenericAnyAlternatives")
                                .addField(messageField("value", 1, ".google.protobuf.Any"))
                )
                .addMessageType(anyPayloadDescriptor())
                .addMessageType(secondAnyPayloadDescriptor())
                .build();
    }

    static FileDescriptorProto selfReferentialAnyRootFile() {
        return selfReferentialAnyFile(messageField("payload", 1, ".google.protobuf.Any"), "self-referential-any-root.proto");
    }

    static FileDescriptorProto incompatibleSelfReferentialAnySchemaFile() {
        return selfReferentialAnyFile(
                field("payload", 1, FieldDescriptorProto.Type.TYPE_STRING),
                "self-referential-any-schema.proto"
        );
    }

    private static FileDescriptorProto selfReferentialAnyFile(FieldDescriptorProto payloadField, String fileName) {
        return FileDescriptorProto.newBuilder()
                .setName(fileName)
                .setPackage("example")
                .addDependency("google/protobuf/any.proto")
                .addMessageType(
                        DescriptorProto.newBuilder()
                                .setName("SelfReferentialAnyMessage")
                                .addField(payloadField)
                )
                .build();
    }

    private static DescriptorProto anyPayloadDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("AnyPayloadMessage")
                .addField(field("id", 1, FieldDescriptorProto.Type.TYPE_INT64))
                .build();
    }

    private static DescriptorProto secondAnyPayloadDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("SecondAnyPayloadMessage")
                .addField(field("name", 1, FieldDescriptorProto.Type.TYPE_STRING))
                .build();
    }

    @SuppressWarnings("UnstableApiUsage")
    static Type genericAnyListType() {
        return new TypeToken<GenericAnyAlternatives<List<AnyPayloadMessage>>>() {
        }.getType();
    }

    static FileDescriptorProto unsupportedCollectionFile() {
        return FileDescriptorProto.newBuilder()
                .setName("unsupported-collection.proto")
                .setPackage("example")
                .addMessageType(
                        DescriptorProto.newBuilder()
                                .setName("UnsupportedCollectionMessage")
                                .addField(field("value", 1, FieldDescriptorProto.Type.TYPE_STRING))
                )
                .build();
    }

    static FileDescriptorProto resolvedCollectionFile() {
        return resolvedFieldFile("resolved-collection.proto", FieldDescriptorProto.Type.TYPE_STRING);
    }

    private static FileDescriptorProto resolvedFieldFile(String fileName, FieldDescriptorProto.Type fieldType) {
        return FileDescriptorProto.newBuilder()
                .setName(fileName)
                .setPackage("example")
                .addMessageType(
                        DescriptorProto.newBuilder()
                                .setName("ResolvedCollectionMessage")
                                .addField(field("value", 1, fieldType))
                )
                .build();
    }

    static FileDescriptorProto resolvedBytesFile() {
        return resolvedFieldFile("resolved-bytes.proto", FieldDescriptorProto.Type.TYPE_BYTES);
    }

    @SuppressWarnings("UnstableApiUsage")
    static Type resolvedListType() {
        return new TypeToken<ResolvedCollectionMessage<List<String>>>() {
        }.getType();
    }

    @SuppressWarnings("UnstableApiUsage")
    static Type resolvedSetType() {
        return new TypeToken<ResolvedCollectionMessage<Set<String>>>() {
        }.getType();
    }

    @SuppressWarnings("UnstableApiUsage")
    static Type resolvedArrayType() {
        return new TypeToken<ResolvedCollectionMessage<String[]>>() {
        }.getType();
    }

    @SuppressWarnings("UnstableApiUsage")
    static Type resolvedBytesType() {
        return new TypeToken<ResolvedCollectionMessage<byte[]>>() {
        }.getType();
    }

    static FileDescriptorProto collectionValuedMapsFile() {
        return FileDescriptorProto.newBuilder()
                .setName("collection-valued-maps.proto")
                .setPackage("example")
                .addMessageType(
                        DescriptorProto.newBuilder()
                                .setName("CollectionValuedMapsMessage")
                                .addNestedType(stringMapEntry("KeysEntry"))
                                .addNestedType(stringMapEntry("ValuesEntry"))
                                .addField(mapField("keys", 1, ".example.CollectionValuedMapsMessage.KeysEntry"))
                                .addField(mapField("values", 2, ".example.CollectionValuedMapsMessage.ValuesEntry"))
                )
                .build();
    }

    private static DescriptorProto stringMapEntry(String name) {
        return DescriptorProto.newBuilder()
                .setName(name)
                .setOptions(MessageOptions.newBuilder().setMapEntry(true))
                .addField(field("key", 1, FieldDescriptorProto.Type.TYPE_STRING))
                .addField(field("value", 2, FieldDescriptorProto.Type.TYPE_STRING))
                .build();
    }

    private static FieldDescriptorProto mapField(String name, int number, String typeName) {
        return messageField(name, number, typeName)
                .toBuilder()
                .setLabel(FieldDescriptorProto.Label.LABEL_REPEATED)
                .build();
    }

    /** Provides a generic invalid {@code Any} collection and a valid alternative on the same field number. */
    @ProtoMessage(url = "example.GenericAnyAlternatives")
    @SuppressWarnings("UnusedVariable")
    static final class GenericAnyAlternatives<PayloadType> {
        @ProtoField(1)
        @Any
        private PayloadType first;

        @ProtoField(1)
        @Any
        private SecondAnyPayloadMessage second;
    }

    /** Provides a singular protobuf scalar backed by an unsupported Java collection. */
    @ProtoMessage(url = "example.UnsupportedCollectionMessage")
    @SuppressWarnings("UnusedVariable")
    static final class UnsupportedCollectionMessage {
        @ProtoField(1)
        private Collection<String> value;
    }

    /** Provides a singular generic field whose resolved type is a collection. */
    @ProtoMessage(url = "example.ResolvedCollectionMessage")
    @SuppressWarnings("UnusedVariable")
    static final class ResolvedCollectionMessage<ValueType> {
        @ProtoField(1)
        private ValueType value;
    }

    /** Provides protobuf maps with collection-valued Java keys and values. */
    @ProtoMessage(url = "example.CollectionValuedMapsMessage")
    @SuppressWarnings("UnusedVariable")
    static final class CollectionValuedMapsMessage {
        @ProtoField(1)
        private Map<List<String>, String> keys;

        @ProtoField(2)
        private Map<String, List<String>> values;
    }

    /** Provides a protobuf {@code Any} payload for the generic regression. */
    @ProtoMessage(url = "example.AnyPayloadMessage")
    @SuppressWarnings("UnusedVariable")
    static final class AnyPayloadMessage {
        @ProtoField(1)
        private long id;
    }

    /** Provides a valid alternative beside the generic invalid collection. */
    @ProtoMessage(url = "example.SecondAnyPayloadMessage")
    @SuppressWarnings("UnusedVariable")
    static final class SecondAnyPayloadMessage {
        @ProtoField(1)
        private String name;
    }

    /** Provides a self-referential protobuf {@code Any} payload. */
    @ProtoMessage(url = "example.SelfReferentialAnyMessage")
    @SuppressWarnings("UnusedVariable")
    static final class SelfReferentialAnyMessage {
        @ProtoField(1)
        @Any
        private SelfReferentialAnyMessage payload;
    }
}
