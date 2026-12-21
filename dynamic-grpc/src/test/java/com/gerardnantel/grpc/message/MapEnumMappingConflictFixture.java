package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.google.protobuf.DescriptorProtos.DescriptorProto;
import com.google.protobuf.DescriptorProtos.EnumDescriptorProto;
import com.google.protobuf.DescriptorProtos.EnumValueDescriptorProto;
import com.google.protobuf.DescriptorProtos.FieldDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.DescriptorProtos.MessageOptions;
import com.google.protobuf.DescriptorProtos.MethodDescriptorProto;
import com.google.protobuf.DescriptorProtos.ServiceDescriptorProto;
import io.grpc.stub.StreamObserver;
import java.util.Map;

/**
 * Provides two protobuf map enum descriptors that reuse one synthetic Java map-entry type.
 */
final class MapEnumMappingConflictFixture {
    private MapEnumMappingConflictFixture() {
    }

    static FileDescriptorProto schema(boolean conflictingNumbers) {
        int secondActiveNumber = conflictingNumbers ? 2 : 1;
        return FileDescriptorProto.newBuilder()
                .setName("map-enum-conflict.proto")
                .setPackage("example")
                .addMessageType(
                        DescriptorProto.newBuilder()
                                .setName("MapEnumMessage")
                                .addNestedType(mapEntry("FirstEntry", ".example.FirstStatus"))
                                .addNestedType(mapEntry("SecondEntry", ".example.SecondStatus"))
                                .addField(mapField("first", 1, ".example.MapEnumMessage.FirstEntry"))
                                .addField(mapField("second", 2, ".example.MapEnumMessage.SecondEntry"))
                )
                .addMessageType(compatibleMapMessage())
                .addEnumType(statusEnum("FirstStatus", 1))
                .addEnumType(statusEnum("SecondStatus", secondActiveNumber))
                .addService(service("ConflictingMapService", ".example.MapEnumMessage"))
                .addService(service("CompatibleMapService", ".example.CompatibleMapEnumMessage"))
                .build();
    }

    private static DescriptorProto mapEntry(String name, String enumTypeName) {
        return DescriptorProto.newBuilder()
                .setName(name)
                .setOptions(MessageOptions.newBuilder().setMapEntry(true))
                .addField(field("key", 1, FieldDescriptorProto.Type.TYPE_INT32))
                .addField(enumField("value", 2, enumTypeName))
                .build();
    }

    private static FieldDescriptorProto field(String name, int number, FieldDescriptorProto.Type type) {
        return FieldDescriptorProto.newBuilder().setName(name).setNumber(number).setType(type).build();
    }

    private static FieldDescriptorProto enumField(String name, int number, String typeName) {
        return field(name, number, FieldDescriptorProto.Type.TYPE_ENUM).toBuilder().setTypeName(typeName).build();
    }

    private static FieldDescriptorProto mapField(String name, int number, String typeName) {
        return field(name, number, FieldDescriptorProto.Type.TYPE_MESSAGE)
                .toBuilder()
                .setTypeName(typeName)
                .setLabel(FieldDescriptorProto.Label.LABEL_REPEATED)
                .build();
    }

    private static DescriptorProto compatibleMapMessage() {
        return DescriptorProto.newBuilder()
                .setName("CompatibleMapEnumMessage")
                .addNestedType(mapEntry("StatusesEntry", ".example.FirstStatus"))
                .addField(mapField("statuses", 1, ".example.CompatibleMapEnumMessage.StatusesEntry"))
                .build();
    }

    private static EnumDescriptorProto statusEnum(String name, int activeNumber) {
        return EnumDescriptorProto.newBuilder()
                .setName(name)
                .addValue(enumValue("UNKNOWN", 0))
                .addValue(enumValue("ACTIVE", activeNumber))
                .build();
    }

    private static EnumValueDescriptorProto enumValue(String name, int number) {
        return EnumValueDescriptorProto.newBuilder().setName(name).setNumber(number).build();
    }

    private static ServiceDescriptorProto service(String name, String messageType) {
        return ServiceDescriptorProto.newBuilder()
                .setName(name)
                .addMethod(
                        MethodDescriptorProto.newBuilder()
                                .setName("Call")
                                .setInputType(messageType)
                                .setOutputType(messageType)
                )
                .build();
    }

    @ProtoMessage(url = "example.MapEnumMessage")
    @SuppressWarnings("UnusedVariable")
    static final class SharedMapEntryMetadataMessage {
        @ProtoField(1)
        private Map<Integer, Status> first;

        @ProtoField(2)
        private Map<Integer, Status> second;
    }

    @ProtoMessage(url = "example.CompatibleMapEnumMessage")
    @SuppressWarnings("UnusedVariable")
    static final class CompatibleMapEnumMessage {
        @ProtoField(1)
        private Map<Integer, Status> statuses;

        public CompatibleMapEnumMessage() {
        }
    }

    @GrpcService(name = "example.ConflictingMapService")
    static final class ConflictingMapService {
        @GrpcMethod(name = "Call")
        public void call(
                SharedMapEntryMetadataMessage request,
                StreamObserver<SharedMapEntryMetadataMessage> responses
        ) {
            responses.onNext(request);
            responses.onCompleted();
        }
    }

    @GrpcService(name = "example.CompatibleMapService")
    static final class CompatibleMapService {
        @GrpcMethod(name = "Call")
        public void call(CompatibleMapEnumMessage request, StreamObserver<CompatibleMapEnumMessage> responses) {
            responses.onNext(request);
            responses.onCompleted();
        }
    }

    private enum Status {
        UNKNOWN,
        ACTIVE
    }
}
