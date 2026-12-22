package com.gerardnantel.grpc.moduletest;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.ProtoUnknownFields;
import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.gerardnantel.grpc.protobuf.Any;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.google.protobuf.ByteString;
import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.DescriptorProtos.DescriptorProto;
import com.google.protobuf.DescriptorProtos.FieldDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.DescriptorProtos.MethodDescriptorProto;
import com.google.protobuf.DescriptorProtos.ServiceDescriptorProto;
import com.google.protobuf.Descriptors.FileDescriptor;
import com.google.protobuf.AnyProto;
import com.google.protobuf.UnknownFieldSet;
import com.google.protobuf.WireFormat;
import io.grpc.BindableService;
import io.grpc.CallOptions;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.MethodDescriptor;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.ClientCalls;
import io.grpc.stub.StreamObserver;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import org.junit.Test;

/**
 * Verifies plain-Java service binding and protobuf Any decoding without a Spring application context.
 */
public class ProtoMapperTest {
    @Test
    public void bindsAndCallsServiceWithoutSpring() throws Exception {
        bindAndCall(new ProtoMapper());
    }

    @Test
    public void bindsAndCallsSchemaValidatedServiceWithoutSpring() throws Exception {
        bindAndCall(new ProtoMapper(createCompatibleSchema()));
    }

    @Test
    public void rejectsInvalidSchemaBeforeServiceCanBeServed() throws Exception {
        ProtoSchema schemaWithoutService = ProtoSchema.from(AnyProto.getDescriptor());

        try {
            new ProtoMapper(schemaWithoutService).createBindableService(new PlainJavaEchoService());
            fail("Expected schema validation to fail before creating a bindable service");
        } catch (IllegalArgumentException exception) {
            assertTrue(exception.getMessage(), exception.getMessage().contains("schema contains no such service descriptor"));
        }
    }

    private void bindAndCall(ProtoMapper mapper) throws Exception {
        BindableService service = mapper.createBindableService(new PlainJavaEchoService());
        MethodDescriptor<PlainJavaEchoMessage, PlainJavaEchoMessage> methodDescriptor = getOnlyMethodDescriptor(service);
        MethodDescriptor<byte[], PlainJavaEchoMessage> rawRequestMethodDescriptor = methodDescriptor.toBuilder(
                new ByteArrayMarshaller(),
                methodDescriptor.getResponseMarshaller()
        ).build();
        Server server = ServerBuilder.forPort(0).directExecutor().addService(service).build().start();
        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", server.getPort()).usePlaintext().build();

        try {
            PlainJavaEchoMessage response = ClientCalls.blockingUnaryCall(
                    channel,
                    rawRequestMethodDescriptor,
                    CallOptions.DEFAULT,
                    createRequestBytes()
            );
            assertEquals("hello", response.text);
            assertEquals("nested", response.any.getValue(PlainJavaAnyPayload.class).text);
        } finally {
            channel.shutdownNow();
            server.shutdownNow();
        }
    }

    @SuppressWarnings("unchecked")
    private MethodDescriptor<PlainJavaEchoMessage, PlainJavaEchoMessage> getOnlyMethodDescriptor(BindableService service) {
        return (MethodDescriptor<PlainJavaEchoMessage, PlainJavaEchoMessage>) service.bindService()
                .getMethods()
                .iterator()
                .next()
                .getMethodDescriptor();
    }

    private byte[] createRequestBytes() throws IOException {
        byte[] payloadBytes = createPayloadBytes("nested");
        byte[] anyBytes = createAnyBytes(payloadBytes);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CodedOutputStream codedOutput = CodedOutputStream.newInstance(output);
        codedOutput.writeString(1, "hello");
        codedOutput.writeByteArray(2, anyBytes);
        codedOutput.writeByteArray(3, createPayloadBytes("registered"));
        codedOutput.flush();
        return output.toByteArray();
    }

    private byte[] createPayloadBytes(String text) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CodedOutputStream codedOutput = CodedOutputStream.newInstance(output);
        codedOutput.writeString(1, text);
        codedOutput.flush();
        return output.toByteArray();
    }

    private byte[] createAnyBytes(byte[] payloadBytes) {
        return com.google.protobuf.Any.newBuilder()
                .setTypeUrl("type.googleapis.com/test.PlainJavaAnyPayload")
                .setValue(ByteString.copyFrom(payloadBytes))
                .build()
                .toByteArray();
    }

    private ProtoSchema createCompatibleSchema() throws Exception {
        FileDescriptorProto file = FileDescriptorProto.newBuilder()
                .setName("plain-java-test.proto")
                .setPackage("test")
                .addDependency("google/protobuf/any.proto")
                .addMessageType(echoMessageDescriptor())
                .addMessageType(payloadDescriptor())
                .addService(
                        ServiceDescriptorProto.newBuilder()
                                .setName("EchoService")
                                .addMethod(
                                        MethodDescriptorProto.newBuilder()
                                                .setName("Echo")
                                                .setInputType(".test.PlainJavaEchoMessage")
                                                .setOutputType(".test.PlainJavaEchoMessage")
                                )
                )
                .build();
        return ProtoSchema.from(FileDescriptor.buildFrom(file, new FileDescriptor[] {AnyProto.getDescriptor()}));
    }

    private DescriptorProto echoMessageDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("PlainJavaEchoMessage")
                .addField(field("text", 1, FieldDescriptorProto.Type.TYPE_STRING))
                .addField(messageField("any", 2, ".google.protobuf.Any"))
                .addField(messageField("registered_payload", 3, ".test.PlainJavaAnyPayload"))
                .build();
    }

    private DescriptorProto payloadDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("PlainJavaAnyPayload")
                .addField(field("text", 1, FieldDescriptorProto.Type.TYPE_STRING))
                .build();
    }

    private FieldDescriptorProto field(String name, int number, FieldDescriptorProto.Type type) {
        return FieldDescriptorProto.newBuilder()
                .setName(name)
                .setNumber(number)
                .setType(type)
                .build();
    }

    private FieldDescriptorProto messageField(String name, int number, String typeName) {
        return field(name, number, FieldDescriptorProto.Type.TYPE_MESSAGE)
                .toBuilder()
                .setTypeName(typeName)
                .build();
    }

    @Test
    public void skipsUnknownFieldsButPreservesOpaqueAnyPayloadBytes() throws Exception {
        BindableService service = new ProtoMapper(createCompatibleSchema()).createBindableService(new PlainJavaEchoService());
        MethodDescriptor<PlainJavaEchoMessage, PlainJavaEchoMessage> method = getOnlyMethodDescriptor(service);
        byte[] payload = payloadWithUnknownFields();
        byte[] envelope = createAnyBytes(payload);
        PlainJavaEchoMessage message = method.parseRequest(new ByteArrayInputStream(requestWithUnknownFields(envelope)));

        assertEquals("hello", message.text);
        PlainJavaAnyPayload decoded = message.any.getValue(PlainJavaAnyPayload.class);
        assertEquals("nested", decoded.text);
        assertEquals(java.util.List.of(123), decoded.unknownFields.getField(2).getFixed32List());
        assertArrayEquals(payload, message.any.getRawBytes());
        assertArrayEquals(knownFields(envelope), method.streamResponse(message).readAllBytes());
    }

    private static byte[] payloadWithUnknownFields() throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CodedOutputStream coded = CodedOutputStream.newInstance(output);
        coded.writeFixed32(2, 123);
        coded.writeString(1, "nested");
        coded.flush();
        return output.toByteArray();
    }

    private static byte[] requestWithUnknownFields(byte[] envelope) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CodedOutputStream coded = CodedOutputStream.newInstance(output);
        coded.writeUInt64(4, 123);
        coded.writeString(1, "hello");
        coded.writeUInt64(4, 456);
        coded.writeFixed64(5, 789);
        coded.writeTag(6, WireFormat.WIRETYPE_START_GROUP);
        coded.writeString(1, "not the outer value");
        coded.writeTag(6, WireFormat.WIRETYPE_END_GROUP);
        coded.writeByteArray(2, envelope);
        coded.writeString(536_870_911, "last");
        coded.flush();
        return output.toByteArray();
    }

    private static byte[] knownFields(byte[] envelope) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CodedOutputStream coded = CodedOutputStream.newInstance(output);
        coded.writeString(1, "hello");
        coded.writeByteArray(2, envelope);
        coded.flush();
        return output.toByteArray();
    }

    /**
     * Provides the mapped request and response used by the plain-Java test service.
     */
    @ProtoMessage(url = "test.PlainJavaEchoMessage")
    public static class PlainJavaEchoMessage {
        @ProtoField(1)
        private String text;

        @ProtoField(2)
        private Any any;

        @ProtoField(3)
        @SuppressWarnings("UnusedVariable")
        private PlainJavaAnyPayload registeredPayload;

        public PlainJavaEchoMessage() {
        }

    }

    /**
     * Provides the mapped payload decoded from the protobuf Any value.
     */
    @ProtoMessage(url = "test.PlainJavaAnyPayload")
    public static class PlainJavaAnyPayload {
        @ProtoField(1)
        private String text;

        @ProtoUnknownFields
        private UnknownFieldSet unknownFields;

        public PlainJavaAnyPayload() {
        }

    }

    /**
     * Echoes mapped messages through the plain-Java dynamic service.
     */
    @GrpcService(name = "test.EchoService")
    public static class PlainJavaEchoService {
        @GrpcMethod(name = "Echo")
        public void echo(PlainJavaEchoMessage request, StreamObserver<PlainJavaEchoMessage> responseObserver) {
            responseObserver.onNext(request);
            responseObserver.onCompleted();
        }
    }

    private static final class ByteArrayMarshaller implements MethodDescriptor.Marshaller<byte[]> {
        @Override
        public InputStream stream(byte[] value) {
            return new ByteArrayInputStream(value);
        }

        @Override
        public byte[] parse(InputStream stream) {
            try {
                return stream.readAllBytes();
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
        }
    }
}
