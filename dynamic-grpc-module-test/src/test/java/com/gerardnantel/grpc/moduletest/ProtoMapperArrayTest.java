package com.gerardnantel.grpc.moduletest;

import static com.gerardnantel.grpc.moduletest.ProtoMapperArrayFixture.ArrayElementMessage;
import static com.gerardnantel.grpc.moduletest.ProtoMapperArrayFixture.ArrayElementStatus;
import static com.gerardnantel.grpc.moduletest.ProtoMapperArrayFixture.RawRequestMarshaller;
import static com.gerardnantel.grpc.moduletest.ProtoMapperArrayFixture.RepeatedArrayEchoService;
import static com.gerardnantel.grpc.moduletest.ProtoMapperArrayFixture.RepeatedArrayMessage;
import static com.gerardnantel.grpc.moduletest.ProtoMapperArraySchema.arrayDescriptor;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.google.protobuf.ByteString;
import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.Descriptors.Descriptor;
import com.google.protobuf.Descriptors.EnumValueDescriptor;
import com.google.protobuf.DynamicMessage;
import io.grpc.BindableService;
import io.grpc.CallOptions;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.MethodDescriptor;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.ClientCalls;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.junit.Test;

/**
 * Verifies primitive and reference-component arrays through the public plain-Java mapper API.
 */
public class ProtoMapperArrayTest {
    @Test
    public void parsesPackedAndUnpackedArraysInWireOrder() throws Exception {
        RepeatedArrayEchoService service = new RepeatedArrayEchoService();
        byte[] request = requestBytes();
        assertEquals(11, DynamicMessage.parseFrom(arrayDescriptor(), request).getAllFields().size());

        RepeatedArrayMessage response = invokeArrayEcho(service, request);

        assertArrayEquals(new int[] {4, 4, 9}, service.request.numbers);
        assertArrayEquals(new String[] {"alpha", "alpha"}, service.request.names);
        assertArrayEquals(
                new ArrayElementStatus[] {ArrayElementStatus.SECOND, ArrayElementStatus.THIRD},
                service.request.statuses
        );
        assertArrayEquals(new int[] {7, 5}, nestedValues(service.request.nested));
        assertPayloads(service.request.payloads);
        assertArrayEquals(new int[] {1, 8}, service.request.unsignedNumbers);
        assertArrayEquals(service.request.numbers, response.numbers);
        assertArrayEquals(service.request.names, response.names);
        assertArrayEquals(service.request.statuses, response.statuses);
        assertArrayEquals(nestedValues(service.request.nested), nestedValues(response.nested));
        assertPayloads(response.payloads);
        assertArrayEquals(service.request.unsignedNumbers, response.unsignedNumbers);
    }

    static byte[] requestBytes() throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CodedOutputStream codedOutput = CodedOutputStream.newInstance(output);
        codedOutput.writeInt32(1, 4);
        codedOutput.writeByteArray(1, packedInts(4, 9));
        codedOutput.writeString(2, "alpha");
        codedOutput.writeString(2, "alpha");
        codedOutput.writeByteArray(3, packedInts(11, 7));
        codedOutput.writeByteArray(4, encodeNestedValue(7));
        codedOutput.writeByteArray(4, encodeNestedValue(5));
        codedOutput.writeByteArray(5, new byte[] {1, 2});
        codedOutput.writeByteArray(5, new byte[] {1, 2});
        codedOutput.writeByteArray(6, packedInts(1, 8));
        codedOutput.writeByteArray(7, encodeGenericStrings("generic", "generic"));
        codedOutput.writeByteArray(8, encodeUnsignedValues(-1, 7));
        codedOutput.writeByteArray(9, encodeUnsignedValues(-1, 7));
        codedOutput.writeByteArray(10, encodeFixed64Box(11L));
        codedOutput.writeByteArray(10, encodeFixed64Box(13L));
        codedOutput.writeByteArray(11, encodeGenericParent(17L, 19L));
        codedOutput.flush();
        return output.toByteArray();
    }

    private static byte[] packedInts(int... values) throws IOException {
        return RepeatedFieldEncoding.encodePackedInts(values);
    }

    private static byte[] encodeNestedValue(int value) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CodedOutputStream codedOutput = CodedOutputStream.newInstance(output);
        codedOutput.writeInt32(1, value);
        codedOutput.flush();
        return output.toByteArray();
    }

    private static byte[] encodeGenericStrings(String... values) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CodedOutputStream codedOutput = CodedOutputStream.newInstance(output);
        for (String value : values) {
            codedOutput.writeString(1, value);
        }
        codedOutput.flush();
        return output.toByteArray();
    }

    private static byte[] encodeUnsignedValues(int... values) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CodedOutputStream codedOutput = CodedOutputStream.newInstance(output);
        for (int value : values) {
            codedOutput.writeUInt32(1, value);
        }
        codedOutput.flush();
        return output.toByteArray();
    }

    private static byte[] encodeFixed64Box(long value) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CodedOutputStream codedOutput = CodedOutputStream.newInstance(output);
        codedOutput.writeFixed64(1, value);
        codedOutput.flush();
        return output.toByteArray();
    }

    private static byte[] encodeGenericParent(long... values) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CodedOutputStream codedOutput = CodedOutputStream.newInstance(output);
        for (long value : values) {
            codedOutput.writeByteArray(1, encodeFixed64Box(value));
        }
        codedOutput.writeByteArray(2, encodeFixed64Box(23L));
        codedOutput.writeByteArray(3, encodeFixed64Box(29L));
        codedOutput.writeByteArray(3, encodeFixed64Box(31L));
        codedOutput.writeByteArray(4, encodeBoxHolder(37L));
        codedOutput.flush();
        return output.toByteArray();
    }

    private static byte[] encodeBoxHolder(long value) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CodedOutputStream codedOutput = CodedOutputStream.newInstance(output);
        codedOutput.writeByteArray(1, encodeFixed64Box(value));
        codedOutput.flush();
        return output.toByteArray();
    }

    static RepeatedArrayMessage invokeArrayEcho(RepeatedArrayEchoService implementation, byte[] request)
            throws Exception {
        BindableService service = mapper().createBindableService(implementation);
        MethodDescriptor<RepeatedArrayMessage, RepeatedArrayMessage> method = onlyMethod(service);
        MethodDescriptor<byte[], RepeatedArrayMessage> rawRequestMethod = method
                .toBuilder(new RawRequestMarshaller(), method.getResponseMarshaller())
                .build();
        Server server = ServerBuilder.forPort(0).directExecutor().addService(service).build().start();
        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", server.getPort()).usePlaintext().build();
        try {
            return ClientCalls.blockingUnaryCall(channel, rawRequestMethod, CallOptions.DEFAULT, request);
        } finally {
            channel.shutdownNow();
            server.shutdownNow();
        }
    }

    private static ProtoMapper mapper() throws Exception {
        return new ProtoMapper(ProtoSchema.from(arrayDescriptor().getFile()));
    }

    @SuppressWarnings("unchecked")
    private static MethodDescriptor<RepeatedArrayMessage, RepeatedArrayMessage> onlyMethod(BindableService service) {
        return (MethodDescriptor<RepeatedArrayMessage, RepeatedArrayMessage>) service.bindService()
                .getMethods()
                .iterator()
                .next()
                .getMethodDescriptor();
    }

    private static int[] nestedValues(ArrayElementMessage[] messages) {
        int[] values = new int[messages.length];
        for (int index = 0; index < messages.length; index++) {
            values[index] = messages[index].value;
        }
        return values;
    }

    private static void assertPayloads(byte[][] payloads) {
        assertEquals(2, payloads.length);
        assertArrayEquals(new byte[] {1, 2}, payloads[0]);
        assertArrayEquals(new byte[] {1, 2}, payloads[1]);
    }

    @Test
    public void serializesArraysInIndexOrder() throws Exception {
        RepeatedArrayEchoService service = new RepeatedArrayEchoService();
        RepeatedArrayMessage response = invokeArrayEcho(service, requestBytes());

        DynamicMessage serialized = DynamicMessage.parseFrom(arrayDescriptor(), serialize(response));
        Descriptor descriptor = serialized.getDescriptorForType();

        assertEquals(List.of(4, 4, 9), serialized.getField(descriptor.findFieldByNumber(1)));
        assertEquals(List.of("alpha", "alpha"), serialized.getField(descriptor.findFieldByNumber(2)));
        assertEquals(List.of("SECOND", "THIRD"), enumNames(serialized, 3));
        assertEquals(List.of(7, 5), nestedDynamicValues(serialized, 4));
        assertEquals(
                List.of(ByteString.copyFrom(new byte[] {1, 2}), ByteString.copyFrom(new byte[] {1, 2})),
                serialized.getField(descriptor.findFieldByNumber(5))
        );
        assertEquals(List.of(1, 8), serialized.getField(descriptor.findFieldByNumber(6)));
    }

    static byte[] serialize(RepeatedArrayMessage message) throws Exception {
        BindableService service = mapper().createBindableService(new RepeatedArrayEchoService());
        InputStream serialized = onlyMethod(service).getResponseMarshaller().stream(message);
        return serialized.readAllBytes();
    }

    @SuppressWarnings("unchecked")
    private static List<String> enumNames(DynamicMessage message, int fieldNumber) {
        List<EnumValueDescriptor> values = (List<EnumValueDescriptor>) message
                .getField(message.getDescriptorForType().findFieldByNumber(fieldNumber));
        return values.stream().map(EnumValueDescriptor::getName).toList();
    }

    @SuppressWarnings("unchecked")
    private static List<Integer> nestedDynamicValues(DynamicMessage message, int fieldNumber) {
        List<DynamicMessage> values = (List<DynamicMessage>) message
                .getField(message.getDescriptorForType().findFieldByNumber(fieldNumber));
        return values.stream().map(value -> (Integer) value.getField(value.getDescriptorForType().findFieldByNumber(1))).toList();
    }

    @Test
    public void leavesAbsentRepeatedArraysAtTheirJavaDefault() throws Exception {
        RepeatedArrayEchoService service = new RepeatedArrayEchoService();

        RepeatedArrayMessage response = invokeArrayEcho(service, new byte[0]);

        assertNull(service.request.numbers);
        assertNull(service.request.names);
        assertNull(service.request.statuses);
        assertNull(service.request.nested);
        assertNull(service.request.payloads);
        assertNull(service.request.unsignedNumbers);
        assertNull(service.request.strings);
        assertNull(service.request.unsignedArray);
        assertNull(service.request.unsignedList);
        assertNull(service.request.fixed64Boxes);
        assertNull(service.request.inheritedBoxes);
        assertNull(response.numbers);
        assertArrayEquals(new byte[0], serialize(response));
    }

}
