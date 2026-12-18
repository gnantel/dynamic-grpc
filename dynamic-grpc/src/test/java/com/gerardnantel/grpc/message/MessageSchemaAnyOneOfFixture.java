package com.gerardnantel.grpc.message;

import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.anyPayloadMessageDescriptor;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.messageField;
import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.secondAnyPayloadMessageDescriptor;

import com.gerardnantel.grpc.Any;
import com.gerardnantel.grpc.OneOf;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.google.protobuf.DescriptorProtos.DescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.DescriptorProtos.OneofDescriptorProto;

/**
 * Provides duplicate-number {@code Any} alternatives that incorrectly participate in protobuf oneof groups.
 */
final class MessageSchemaAnyOneOfFixture {
    private MessageSchemaAnyOneOfFixture() {
    }

    static FileDescriptorProto duplicateAnyOneOfFieldsFile(String messageName) {
        DescriptorProto message = DescriptorProto.newBuilder()
                .setName(messageName)
                .addOneofDecl(OneofDescriptorProto.newBuilder().setName("choice"))
                .addField(messageField("value", 1, ".google.protobuf.Any").toBuilder().setOneofIndex(0))
                .build();
        return FileDescriptorProto.newBuilder()
                .setName("duplicate-any-oneof-fields.proto")
                .setPackage("example")
                .addDependency("google/protobuf/any.proto")
                .addMessageType(message)
                .addMessageType(anyPayloadMessageDescriptor())
                .addMessageType(secondAnyPayloadMessageDescriptor())
                .build();
    }

    /** Provides duplicate {@code Any} alternatives that are all members of one oneof group. */
    @ProtoMessage(url = "example.OneOfAnyAlternativesMessage")
    @SuppressWarnings("UnusedVariable")
    static final class OneOfAnyAlternativesMessage {
        @ProtoField(1)
        @Any
        @OneOf(name = "choice")
        private MessageSchemaValidatorFixture.AnyPayloadMessage first;

        @ProtoField(1)
        @Any
        @OneOf(name = "choice")
        private MessageSchemaValidatorFixture.SecondAnyPayloadMessage second;
    }

    /** Provides duplicate {@code Any} alternatives with one member of a oneof group. */
    @ProtoMessage(url = "example.PartialOneOfAnyAlternativesMessage")
    @SuppressWarnings("UnusedVariable")
    static final class PartialOneOfAnyAlternativesMessage {
        @ProtoField(1)
        @Any
        @OneOf(name = "choice")
        private MessageSchemaValidatorFixture.AnyPayloadMessage first;

        @ProtoField(1)
        @Any
        private MessageSchemaValidatorFixture.SecondAnyPayloadMessage second;
    }
}
