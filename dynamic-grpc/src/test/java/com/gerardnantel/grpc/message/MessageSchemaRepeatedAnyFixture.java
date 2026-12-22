package com.gerardnantel.grpc.message;

import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.field;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.repeatedMessageField;

import com.gerardnantel.grpc.Any;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.google.protobuf.DescriptorProtos.DescriptorProto;
import com.google.protobuf.DescriptorProtos.FieldDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;

/**
 * Provides an invalid repeated array target for protobuf Any validation.
 */
final class MessageSchemaRepeatedAnyFixture {
    private MessageSchemaRepeatedAnyFixture() {
    }

    static FileDescriptorProto repeatedAnyFile() {
        return FileDescriptorProto.newBuilder()
                .setName("repeated-any.proto")
                .setPackage("example")
                .addDependency("google/protobuf/any.proto")
                .addMessageType(
                        DescriptorProto.newBuilder()
                                .setName("RepeatedAnyArrayMessage")
                                .addField(repeatedMessageField("payloads", 1, ".google.protobuf.Any"))
                )
                .addMessageType(
                        DescriptorProto.newBuilder()
                                .setName("RepeatedAnyPayload")
                                .addField(field("id", 1, FieldDescriptorProto.Type.TYPE_INT64))
                )
                .build();
    }

    @ProtoMessage(url = "example.RepeatedAnyArrayMessage")
    @SuppressWarnings("UnusedVariable")
    static final class RepeatedAnyArrayMessage {
        @ProtoField(1)
        @Any
        private RepeatedAnyPayload[] payloads;
    }

    @ProtoMessage(url = "example.RepeatedAnyPayload")
    @SuppressWarnings("UnusedVariable")
    static final class RepeatedAnyPayload {
        @ProtoField(1)
        private long id;
    }
}
