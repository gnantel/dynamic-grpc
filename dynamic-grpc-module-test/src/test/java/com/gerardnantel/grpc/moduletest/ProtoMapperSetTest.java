package com.gerardnantel.grpc.moduletest;

import static com.gerardnantel.grpc.moduletest.ProtoMapperArrayFixture.RawRequestMarshaller;
import static com.gerardnantel.grpc.moduletest.ProtoMapperSetFixture.RepeatedSetEchoService;
import static com.gerardnantel.grpc.moduletest.ProtoMapperSetFixture.RepeatedSetMessage;
import static com.gerardnantel.grpc.moduletest.ProtoMapperSetFixture.RepeatedSetStatus;
import static com.gerardnantel.grpc.moduletest.ProtoMapperSetFixture.initialHashNames;
import static com.gerardnantel.grpc.moduletest.ProtoMapperSetFixture.initialImmutableNames;
import static com.gerardnantel.grpc.moduletest.ProtoMapperSetSchema.setDescriptor;
import static com.gerardnantel.grpc.moduletest.RepeatedFieldEncoding.encodePackedInts;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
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
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.junit.Test;

/**
 * Verifies insertion-ordered sets through the public plain-Java mapper API.
 */
public class ProtoMapperSetTest {
    @Test
    public void parsesSetsWithInsertionOrderAndDuplicateCollapse() throws Exception {
        RepeatedSetEchoService service = new RepeatedSetEchoService();
        byte[] request = requestBytes();
        RepeatedSetMessage response = invokeSetEcho(service, request);

        assertLinkedHashSet(service.request.numbers, List.of(4, 9));
        assertLinkedHashSet(service.request.names, List.of("beta", "alpha"));
        assertLinkedHashSet(service.request.statuses, List.of(RepeatedSetStatus.SECOND, RepeatedSetStatus.THIRD));
        assertEquals(List.of(7, 5), service.request.nested.stream().map(value -> value.value).toList());
        assertLinkedHashSet(service.request.inheritedNames.values, List.of("generic", "last"));
        assertLinkedHashSet(service.request.unsignedNumbers, List.of(1, 8));
        assertNormalizedInitializedSet(
                service.request.initializedHashNames,
                initialHashNames(),
                "hash-new"
        );
        assertNormalizedInitializedSet(
                service.request.initializedImmutableNames,
                initialImmutableNames(),
                "immutable-new"
        );
        assertLinkedHashSet(service.request.typeVariableSet.values, List.of(12, 4));
        assertEquals(service.request.numbers, response.numbers);
    }

    private static byte[] requestBytes() throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CodedOutputStream codedOutput = CodedOutputStream.newInstance(output);
        codedOutput.writeInt32(1, 4);
        codedOutput.writeByteArray(1, encodePackedInts(4, 9));
        codedOutput.writeString(2, "beta");
        codedOutput.writeString(2, "alpha");
        codedOutput.writeString(2, "beta");
        codedOutput.writeByteArray(3, encodePackedInts(11, 11, 7));
        codedOutput.writeByteArray(4, encodeNestedValue(7));
        codedOutput.writeByteArray(4, encodeNestedValue(5));
        codedOutput.writeByteArray(5, encodeGenericNames("generic", "generic", "last"));
        codedOutput.writeByteArray(6, encodePackedInts(1, 8, 1));
        codedOutput.writeString(7, "shared");
        codedOutput.writeString(7, "hash-new");
        codedOutput.writeString(7, "hash-new");
        codedOutput.writeString(8, "shared");
        codedOutput.writeString(8, "immutable-new");
        codedOutput.writeString(8, "immutable-new");
        codedOutput.writeByteArray(9, encodeGenericInts(12, 12, 4));
        codedOutput.flush();
        return output.toByteArray();
    }

    private static byte[] encodeNestedValue(int value) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CodedOutputStream codedOutput = CodedOutputStream.newInstance(output);
        codedOutput.writeInt32(1, value);
        codedOutput.flush();
        return output.toByteArray();
    }

    private static byte[] encodeGenericNames(String... values) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CodedOutputStream codedOutput = CodedOutputStream.newInstance(output);
        for (String value : values) {
            codedOutput.writeString(1, value);
        }
        codedOutput.flush();
        return output.toByteArray();
    }

    private static byte[] encodeGenericInts(int... values) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CodedOutputStream codedOutput = CodedOutputStream.newInstance(output);
        codedOutput.writeByteArray(1, encodePackedInts(values));
        codedOutput.flush();
        return output.toByteArray();
    }

    private static RepeatedSetMessage invokeSetEcho(RepeatedSetEchoService implementation, byte[] request)
            throws Exception {
        BindableService service = mapper().createBindableService(implementation);
        MethodDescriptor<RepeatedSetMessage, RepeatedSetMessage> method = onlyMethod(service);
        MethodDescriptor<byte[], RepeatedSetMessage> rawRequestMethod = method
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
        return new ProtoMapper(ProtoSchema.from(setDescriptor().getFile()));
    }

    @SuppressWarnings("unchecked")
    private static MethodDescriptor<RepeatedSetMessage, RepeatedSetMessage> onlyMethod(BindableService service) {
        return (MethodDescriptor<RepeatedSetMessage, RepeatedSetMessage>) service.bindService()
                .getMethods()
                .iterator()
                .next()
                .getMethodDescriptor();
    }

    private static void assertLinkedHashSet(Iterable<?> actual, List<?> expected) {
        assertTrue(actual instanceof LinkedHashSet);
        assertEquals(expected, iterableValues(actual));
    }

    private static List<?> iterableValues(Iterable<?> values) {
        List<Object> copiedValues = new ArrayList<>();
        values.forEach(copiedValues::add);
        return copiedValues;
    }

    private static void assertNormalizedInitializedSet(
            Collection<String> actual,
            Collection<String> initialValues,
            String parsedValue
    ) {
        List<String> expectedValues = new ArrayList<>(initialValues);
        expectedValues.add(parsedValue);
        assertLinkedHashSet(actual, expectedValues);
        assertTrue(actual.add("mutable"));
    }

    @Test
    public void parsedSetsAreMutableAndSerializeInIterationOrder() throws Exception {
        RepeatedSetMessage message = invokeSetEcho(new RepeatedSetEchoService(), requestBytes());
        message.numbers.add(3);
        message.names.remove("beta");
        message.names.add("omega");

        DynamicMessage serialized = DynamicMessage.parseFrom(setDescriptor(), serialize(message));
        Descriptor descriptor = serialized.getDescriptorForType();

        assertEquals(List.of(4, 9, 3), serialized.getField(descriptor.findFieldByNumber(1)));
        assertEquals(List.of("alpha", "omega"), serialized.getField(descriptor.findFieldByNumber(2)));
        assertEquals(List.of("SECOND", "THIRD"), enumNames(serialized, 3));
        assertEquals(List.of(7, 5), nestedValues(serialized, 4));
        assertEquals(List.of("generic", "last"), nestedStringValues(serialized, 5));
        assertEquals(List.of(1, 8), serialized.getField(descriptor.findFieldByNumber(6)));
        assertEquals(List.of(12, 4), nestedIntegerValues(serialized, 9));
    }

    @Test
    public void normalizesSetsWhenEmptyPackedFieldsArePresent() throws Exception {
        RepeatedSetEchoService service = new RepeatedSetEchoService();

        invokeSetEcho(service, emptyPackedRequestBytes());

        assertLinkedHashSet(service.request.initializedEmptyPackedNumbers, List.of(21));
        assertLinkedHashSet(service.request.emptyPackedNumbers, List.of());
        DynamicMessage serialized = DynamicMessage.parseFrom(setDescriptor(), serialize(service.request));
        Descriptor descriptor = serialized.getDescriptorForType();
        assertEquals(List.of(21), serialized.getField(descriptor.findFieldByNumber(10)));
        assertEquals(List.of(), serialized.getField(descriptor.findFieldByNumber(11)));
        assertTrue(service.request.initializedEmptyPackedNumbers.add(22));
        assertTrue(service.request.emptyPackedNumbers.add(23));
    }

    private static byte[] emptyPackedRequestBytes() throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CodedOutputStream codedOutput = CodedOutputStream.newInstance(output);
        codedOutput.writeByteArray(10, new byte[0]);
        codedOutput.writeByteArray(11, new byte[0]);
        codedOutput.flush();
        return output.toByteArray();
    }

    private static byte[] serialize(RepeatedSetMessage message) throws Exception {
        BindableService service = mapper().createBindableService(new RepeatedSetEchoService());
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
    private static List<Integer> nestedValues(DynamicMessage message, int fieldNumber) {
        List<DynamicMessage> values = (List<DynamicMessage>) message
                .getField(message.getDescriptorForType().findFieldByNumber(fieldNumber));
        return values.stream().map(value -> (Integer) value.getField(value.getDescriptorForType().findFieldByNumber(1))).toList();
    }

    @SuppressWarnings("unchecked")
    private static List<String> nestedStringValues(DynamicMessage message, int fieldNumber) {
        DynamicMessage parent = (DynamicMessage) message.getField(message.getDescriptorForType().findFieldByNumber(fieldNumber));
        return (List<String>) parent.getField(parent.getDescriptorForType().findFieldByNumber(1));
    }

    @SuppressWarnings("unchecked")
    private static List<Integer> nestedIntegerValues(DynamicMessage message, int fieldNumber) {
        DynamicMessage parent = (DynamicMessage) message.getField(message.getDescriptorForType().findFieldByNumber(fieldNumber));
        return (List<Integer>) parent.getField(parent.getDescriptorForType().findFieldByNumber(1));
    }

    @Test
    public void leavesAbsentUninitializedSetsAtTheirJavaDefault() throws Exception {
        RepeatedSetEchoService service = new RepeatedSetEchoService();

        RepeatedSetMessage response = invokeSetEcho(service, new byte[0]);

        assertNull(service.request.numbers);
        assertNull(service.request.names);
        assertNull(service.request.statuses);
        assertNull(service.request.nested);
        assertNull(service.request.inheritedNames);
        assertNull(service.request.unsignedNumbers);
        assertEquals(initialHashNames(), service.request.initializedHashNames);
        assertEquals(initialImmutableNames(), service.request.initializedImmutableNames);
        assertNull(service.request.typeVariableSet);
        assertEquals(Set.of(21), service.request.initializedEmptyPackedNumbers);
        assertNull(service.request.emptyPackedNumbers);
        assertNull(response.numbers);
    }

}
