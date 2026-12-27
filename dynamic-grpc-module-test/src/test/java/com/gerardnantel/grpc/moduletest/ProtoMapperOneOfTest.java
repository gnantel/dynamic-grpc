package com.gerardnantel.grpc.moduletest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.OneOf;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.google.protobuf.ByteString;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.Descriptors.FileDescriptor;
import com.google.protobuf.DynamicMessage;
import com.google.protobuf.TextFormat;
import io.grpc.MethodDescriptor;
import io.grpc.stub.StreamObserver;
import org.junit.Test;

/** Checks oneof selection and default-value presence across inferred names, explicit numbers and explicit groups. */
public class ProtoMapperOneOfTest {
    @Test
    public void lastSelectionWinsAndAnEmptyStringRemainsPresent() throws Exception {
        var file = schema();
        var method = bind(new ProtoMapper(ProtoSchema.from(file)));
        var text = message(file, "display_text: ''");
        var count = message(file, "count: 7");
        var enabled = message(file, "enabled: true");
        var input = enabled.concat(count).concat(text);

        Choice parsed = method.parseRequest(input.newInput());
        assertNull(parsed.enabled);
        assertNull(parsed.amount);
        assertEquals("", parsed.displayText);
        assertEquals(text, ByteString.readFrom(method.streamResponse(parsed)));
    }

    @Test
    public void keepsDescriptorEnumNumbersAndSelectedEnumDefaults() throws Exception {
        var file = schema();
        var method = bind(new ProtoMapper(ProtoSchema.from(file)));
        var parsed = method.parseRequest(message(file, "state: READY").newInput());
        assertEquals(State.READY, parsed.state);
        parsed.state = State.UNKNOWN;
        assertEquals(message(file, "state: UNKNOWN"), ByteString.readFrom(method.streamResponse(parsed)));
    }

    @Test
    public void rejectsPrimitiveMembersWithoutPoisoningLaterBindings() throws Exception {
        var file = schema();
        var mapper = new ProtoMapper(ProtoSchema.from(file));
        InvalidService invalid = (request, responses) -> responses.onCompleted();
        var failure = assertThrows(IllegalArgumentException.class, () -> mapper.createBindableService(invalid));
        assertTrue(failure.getMessage(), failure.getMessage().contains("nullable Java type for oneof 'selection'"));

        var method = bind(mapper);
        var zero = message(file, "count: 0");
        var parsed = method.parseRequest(message(file, "display_text: 'first'").concat(zero).newInput());
        assertNull(parsed.displayText);
        assertEquals(Integer.valueOf(0), parsed.amount);
        assertEquals(zero, ByteString.readFrom(method.streamResponse(parsed)));
    }

    @Test
    public void doesNotInferOneOfMembershipWithoutSchema() throws Exception {
        var file = schema();
        var method = bind(new ProtoMapper());
        var enabled = message(file, "enabled: true");
        var parsed = method.parseRequest(enabled.concat(message(file, "count: 0")).newInput());
        assertTrue(parsed.enabled);
        assertEquals(Integer.valueOf(0), parsed.amount);
        assertEquals(enabled, ByteString.readFrom(method.streamResponse(parsed)));
    }

    private static FileDescriptor schema() throws Exception {
        var file = FileDescriptorProto.newBuilder();
        TextFormat.merge("""
                name: "choice.proto"
                package: "test"
                syntax: "proto3"
                enum_type {
                  name: "State"
                  value { name: "UNKNOWN" number: 0 }
                  value { name: "READY" number: 11 }
                }
                message_type {
                  name: "Choice"
                  oneof_decl { name: "selection" }
                  oneof_decl { name: "_optional_count" }
                  field { name: "display_text" number: 1 type: TYPE_STRING oneof_index: 0 }
                  field { name: "count" number: 2 type: TYPE_INT32 oneof_index: 0 }
                  field { name: "enabled" number: 3 type: TYPE_BOOL oneof_index: 0 }
                  field { name: "state" number: 5 type: TYPE_ENUM type_name: ".test.State" oneof_index: 0 }
                  field { name: "optional_count" number: 4 type: TYPE_INT32 oneof_index: 1 proto3_optional: true }
                }
                service {
                  name: "ChoiceService"
                  method { name: "Echo" input_type: ".test.Choice" output_type: ".test.Choice" }
                }
                """, file);
        return FileDescriptor.buildFrom(file.build(), new FileDescriptor[0]);
    }

    @SuppressWarnings("unchecked")
    private static MethodDescriptor<Choice, Choice> bind(ProtoMapper mapper) {
        ChoiceService service = (request, responses) -> responses.onCompleted();
        return (MethodDescriptor<Choice, Choice>) mapper.createBindableService(service)
                .bindService()
                .getMethods()
                .iterator()
                .next()
                .getMethodDescriptor();
    }

    private static ByteString message(FileDescriptor file, String text) throws Exception {
        var builder = DynamicMessage.newBuilder(file.findMessageTypeByName("Choice"));
        TextFormat.merge(text, builder);
        return builder.build().toByteString();
    }

    @GrpcService(name = "test.ChoiceService")
    private interface ChoiceService {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void echo(Choice request, StreamObserver<Choice> responses);
    }

    @GrpcService(name = "test.ChoiceService")
    private interface InvalidService {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void echo(PrimitiveChoice request, StreamObserver<Choice> responses);
    }

    private enum State {
        UNKNOWN,
        READY
    }

    @ProtoMessage(url = "test.Choice")
    public static class Choice {
        String displayText;
        @ProtoField(2)
        Integer amount;
        @ProtoField(3)
        @OneOf(name = "selection")
        Boolean enabled;
        State state;
        int optionalCount;
    }

    @ProtoMessage(url = "test.Choice")
    public static class PrimitiveChoice {
        String displayText;
        int count;
        Boolean enabled;
        State state;
        int optionalCount;
    }
}
