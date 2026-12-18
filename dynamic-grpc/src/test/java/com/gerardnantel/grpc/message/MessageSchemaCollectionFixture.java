package com.gerardnantel.grpc.message;

import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.field;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.messageField;

import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.google.protobuf.DescriptorProtos.DescriptorProto;
import com.google.protobuf.DescriptorProtos.FieldDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.DescriptorProtos.MessageOptions;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.SortedMap;

/**
 * Provides collection declarations that can and cannot accept parser-created storage.
 */
final class MessageSchemaCollectionFixture {
    private MessageSchemaCollectionFixture() {
    }

    static FileDescriptorProto collectionFile(String messageName) {
        String mapEntryName = ".example." + messageName + ".ValuesEntry";
        return FileDescriptorProto.newBuilder()
                .setName("collections.proto")
                .setPackage("example")
                .addMessageType(
                        DescriptorProto.newBuilder()
                                .setName(messageName)
                                .addNestedType(mapEntryDescriptor())
                                .addField(repeatedStringField())
                                .addField(mapField(mapEntryName))
                )
                .build();
    }

    private static DescriptorProto mapEntryDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("ValuesEntry")
                .setOptions(MessageOptions.newBuilder().setMapEntry(true))
                .addField(field("key", 1, FieldDescriptorProto.Type.TYPE_STRING))
                .addField(field("value", 2, FieldDescriptorProto.Type.TYPE_STRING))
                .build();
    }

    private static FieldDescriptorProto repeatedStringField() {
        return field("names", 1, FieldDescriptorProto.Type.TYPE_STRING)
                .toBuilder()
                .setLabel(FieldDescriptorProto.Label.LABEL_REPEATED)
                .build();
    }

    private static FieldDescriptorProto mapField(String mapEntryName) {
        return messageField("values", 2, mapEntryName)
                .toBuilder()
                .setLabel(FieldDescriptorProto.Label.LABEL_REPEATED)
                .build();
    }

    /** Declares collection implementations incompatible with parser-created storage. */
    @ProtoMessage(url = "example.IncompatibleCollectionsMessage")
    @SuppressWarnings("UnusedVariable")
    static final class IncompatibleCollectionsMessage {
        @ProtoField(1)
        private LinkedList<String> names;

        @ProtoField(2)
        private SortedMap<String, String> values;
    }

    /** Declares collection implementations that accept parser-created storage. */
    @ProtoMessage(url = "example.CompatibleCollectionsMessage")
    @SuppressWarnings("UnusedVariable")
    static final class CompatibleCollectionsMessage {
        @ProtoField(1)
        private ArrayList<String> names;

        @ProtoField(2)
        private HashMap<String, String> values;
    }
}
