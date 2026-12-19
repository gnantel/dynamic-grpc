package com.gerardnantel.grpc.moduletest;

import static com.gerardnantel.grpc.moduletest.ProtoMapperEnumFixture.DescriptorStatus;
import static com.gerardnantel.grpc.moduletest.ProtoMapperEnumFixture.EnumEchoService;
import static com.gerardnantel.grpc.moduletest.ProtoMapperEnumFixture.EnumShapesMessage;
import static com.gerardnantel.grpc.moduletest.ProtoMapperEnumFixture.RawBytesMarshaller;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.DescriptorProtos.DescriptorProto;
import com.google.protobuf.DescriptorProtos.EnumDescriptorProto;
import com.google.protobuf.DescriptorProtos.EnumValueDescriptorProto;
import com.google.protobuf.DescriptorProtos.FieldDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.DescriptorProtos.MessageOptions;
import com.google.protobuf.DescriptorProtos.MethodDescriptorProto;
import com.google.protobuf.DescriptorProtos.ServiceDescriptorProto;
import com.google.protobuf.Descriptors.FileDescriptor;
import io.grpc.BindableService;
import io.grpc.CallOptions;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.MethodDescriptor;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.ClientCalls;
import io.grpc.stub.StreamObserver;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;

/**
 * Verifies schema-backed enum mapping through the public plain-Java mapper API.
 */
public class ProtoMapperEnumTest {
    @Test
    public void parsesAndSerializesScalarNestedRepeatedAndMapEnums() throws Exception {
        EnumEchoService service = new EnumEchoService();
        EnumShapesMessage response = call(service, allShapesRequest());

        assertEquals(DescriptorStatus.SECOND, service.request.scalar);
        assertEquals(DescriptorStatus.THIRD, service.request.nested.status);
        assertEquals(List.of(DescriptorStatus.SECOND, DescriptorStatus.THIRD), service.request.repeated);
        assertEquals(Map.of(5, DescriptorStatus.THIRD), service.request.statusById);
        assertEquals(DescriptorStatus.SECOND, response.scalar);
        assertEquals(DescriptorStatus.THIRD, response.nested.status);
        assertEquals(List.of(DescriptorStatus.SECOND, DescriptorStatus.THIRD), response.repeated);
        assertEquals(Map.of(5, DescriptorStatus.THIRD), response.statusById);
    }

    private static byte[] allShapesRequest() throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CodedOutputStream codedOutput = CodedOutputStream.newInstance(output);
        codedOutput.writeEnum(1, 11);
        codedOutput.writeByteArray(2, scalarRequest(7));
        codedOutput.writeByteArray(3, packedEnums(11, 7));
        codedOutput.writeByteArray(4, mapEntry(5, 7));
        codedOutput.flush();
        return output.toByteArray();
    }

    private static byte[] scalarRequest(int number) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CodedOutputStream codedOutput = CodedOutputStream.newInstance(output);
        codedOutput.writeEnum(1, number);
        codedOutput.flush();
        return output.toByteArray();
    }

    private static byte[] packedEnums(int... numbers) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CodedOutputStream codedOutput = CodedOutputStream.newInstance(output);
        for (int number : numbers) {
            codedOutput.writeEnumNoTag(number);
        }
        codedOutput.flush();
        return output.toByteArray();
    }

    private static byte[] mapEntry(int key, int value) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CodedOutputStream codedOutput = CodedOutputStream.newInstance(output);
        codedOutput.writeInt32(1, key);
        codedOutput.writeEnum(2, value);
        codedOutput.flush();
        return output.toByteArray();
    }

    private static EnumShapesMessage call(EnumEchoService implementation, byte[] request) throws Exception {
        BindableService service = new ProtoMapper(schema()).createBindableService(implementation);
        MethodDescriptor<EnumShapesMessage, EnumShapesMessage> method = onlyMethod(service);
        MethodDescriptor<byte[], EnumShapesMessage> rawRequestMethod = method.toBuilder(
                new RawBytesMarshaller(),
                method.getResponseMarshaller()
        ).build();
        Server server = ServerBuilder.forPort(0).directExecutor().addService(service).build().start();
        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", server.getPort()).usePlaintext().build();
        try {
            return ClientCalls.blockingUnaryCall(channel, rawRequestMethod, CallOptions.DEFAULT, request);
        } finally {
            channel.shutdownNow();
            server.shutdownNow();
        }
    }

    private static ProtoSchema schema() throws Exception {
        FileDescriptorProto file = FileDescriptorProto.newBuilder()
                .setName("enum-public-path.proto")
                .setPackage("test")
                .addMessageType(enumShapesDescriptor())
                .addMessageType(nestedDescriptor())
                .addEnumType(statusDescriptor())
                .addService(
                        ServiceDescriptorProto.newBuilder()
                                .setName("EnumService")
                                .addMethod(
                                        MethodDescriptorProto.newBuilder()
                                                .setName("Echo")
                                                .setInputType(".test.EnumShapes")
                                                .setOutputType(".test.EnumShapes")
                                )
                )
                .build();
        return ProtoSchema.from(FileDescriptor.buildFrom(file, new FileDescriptor[0]));
    }

    private static DescriptorProto enumShapesDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("EnumShapes")
                .addNestedType(mapEntryDescriptor())
                .addField(enumField("scalar", 1, ".test.Status"))
                .addField(messageField("nested", 2, ".test.NestedStatus"))
                .addField(repeatedEnumField("repeated", 3, ".test.Status"))
                .addField(repeatedMessageField("status_by_id", 4, ".test.EnumShapes.StatusByIdEntry"))
                .build();
    }

    private static DescriptorProto mapEntryDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("StatusByIdEntry")
                .setOptions(MessageOptions.newBuilder().setMapEntry(true))
                .addField(field("key", 1, FieldDescriptorProto.Type.TYPE_INT32))
                .addField(enumField("value", 2, ".test.Status"))
                .build();
    }

    private static FieldDescriptorProto field(String name, int number, FieldDescriptorProto.Type type) {
        return FieldDescriptorProto.newBuilder().setName(name).setNumber(number).setType(type).build();
    }

    private static FieldDescriptorProto enumField(String name, int number, String typeName) {
        return field(name, number, FieldDescriptorProto.Type.TYPE_ENUM).toBuilder().setTypeName(typeName).build();
    }

    private static FieldDescriptorProto messageField(String name, int number, String typeName) {
        return field(name, number, FieldDescriptorProto.Type.TYPE_MESSAGE).toBuilder().setTypeName(typeName).build();
    }

    private static FieldDescriptorProto repeatedEnumField(String name, int number, String typeName) {
        return enumField(name, number, typeName)
                .toBuilder()
                .setLabel(FieldDescriptorProto.Label.LABEL_REPEATED)
                .build();
    }

    private static FieldDescriptorProto repeatedMessageField(String name, int number, String typeName) {
        return messageField(name, number, typeName)
                .toBuilder()
                .setLabel(FieldDescriptorProto.Label.LABEL_REPEATED)
                .build();
    }

    private static DescriptorProto nestedDescriptor() {
        return DescriptorProto.newBuilder()
                .setName("NestedStatus")
                .addField(enumField("status", 1, ".test.Status"))
                .build();
    }

    private static EnumDescriptorProto statusDescriptor() {
        return EnumDescriptorProto.newBuilder()
                .setName("Status")
                .addValue(enumValue("FIRST", 0))
                .addValue(enumValue("SECOND", 11))
                .addValue(enumValue("THIRD", 7))
                .build();
    }

    private static EnumValueDescriptorProto enumValue(String name, int number) {
        return EnumValueDescriptorProto.newBuilder().setName(name).setNumber(number).build();
    }

    @SuppressWarnings("unchecked")
    private static MethodDescriptor<EnumShapesMessage, EnumShapesMessage> onlyMethod(BindableService service) {
        return (MethodDescriptor<EnumShapesMessage, EnumShapesMessage>) service.bindService()
                .getMethods()
                .iterator()
                .next()
                .getMethodDescriptor();
    }

    @Test
    public void usesDescriptorFirstValueAsSerializationDefault() throws Exception {
        EnumShapesMessage response = new EnumShapesMessage();
        response.scalar = DescriptorStatus.FIRST;

        assertArrayEquals(
                new byte[0],
                serializeResponse(new ProtoMapper(schema()), new EnumEchoService(response))
        );
    }

    private static byte[] serializeResponse(ProtoMapper mapper, EnumEchoService implementation) throws Exception {
        BindableService service = mapper.createBindableService(implementation);
        AtomicReference<EnumShapesMessage> response = new AtomicReference<>();
        implementation.echo(new EnumShapesMessage(), responseObserver(response));
        InputStream serialized = onlyMethod(service).getResponseMarshaller().stream(response.get());
        return serialized.readAllBytes();
    }

    private static StreamObserver<EnumShapesMessage> responseObserver(AtomicReference<EnumShapesMessage> response) {
        return new StreamObserver<>() {
            @Override
            public void onNext(EnumShapesMessage value) {
                response.set(value);
            }

            @Override
            public void onError(Throwable error) {
                throw new AssertionError(error);
            }

            @Override
            public void onCompleted() {
            }
        };
    }

    @Test
    public void rejectsFirstJavaEnumConstantWithoutSchema() throws Exception {
        EnumShapesMessage response = new EnumShapesMessage();
        response.scalar = DescriptorStatus.SECOND;

        try {
            serializeResponse(new ProtoMapper(), new EnumEchoService(response));
            fail("Expected schema-free enum serialization to fail");
        } catch (IllegalStateException exception) {
            assertEquals(
                    "Java enum field " + EnumShapesMessage.class.getName()
                            + ".scalar requires a ProtoSchema with its protobuf enum descriptor",
                    exception.getMessage()
            );
        }
    }

}
