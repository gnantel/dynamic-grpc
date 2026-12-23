package com.gerardnantel.grpc.moduletest;

import static com.gerardnantel.grpc.moduletest.ProtoMapperArrayFixture.Fixed64Box;
import static com.gerardnantel.grpc.moduletest.ProtoMapperArrayFixture.RepeatedArrayEchoService;
import static com.gerardnantel.grpc.moduletest.ProtoMapperArrayFixture.RepeatedArrayMessage;
import static com.gerardnantel.grpc.moduletest.ProtoMapperArraySchema.arrayDescriptor;
import static com.gerardnantel.grpc.moduletest.ProtoMapperArrayTest.invokeArrayEcho;
import static com.gerardnantel.grpc.moduletest.ProtoMapperArrayTest.requestBytes;
import static com.gerardnantel.grpc.moduletest.ProtoMapperArrayTest.serialize;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import com.google.protobuf.DynamicMessage;
import java.util.List;
import org.junit.Test;

/**
 * Verifies that generic message components keep their Java types and protobuf encodings through the public mapper API.
 */
public class ProtoMapperGenericArrayTest {
    @Test
    public void parsesAndSerializesResolvedGenericArrayComponents() throws Exception {
        RepeatedArrayEchoService service = new RepeatedArrayEchoService();

        RepeatedArrayMessage response = invokeArrayEcho(service, requestBytes());

        assertSame(String[].class, service.request.strings.values.getClass());
        assertArrayEquals(new String[] {"generic", "generic"}, service.request.strings.values);
        assertSame(String[].class, response.strings.values.getClass());
        DynamicMessage serialized = DynamicMessage.parseFrom(arrayDescriptor(), serialize(response));
        assertEquals(List.of("generic", "generic"), nestedValues(serialized, 7));
    }

    @Test
    public void parsesAndSerializesAnnotatedGenericRepeatedValues() throws Exception {
        RepeatedArrayEchoService service = new RepeatedArrayEchoService();

        RepeatedArrayMessage response = invokeArrayEcho(service, requestBytes());

        assertSame(Integer[].class, service.request.unsignedArray.values.getClass());
        assertArrayEquals(new Integer[] {-1, 7}, service.request.unsignedArray.values);
        assertEquals(List.of(-1, 7), service.request.unsignedList.values);
        assertSame(Integer[].class, response.unsignedArray.values.getClass());
        DynamicMessage serialized = DynamicMessage.parseFrom(arrayDescriptor(), serialize(response));
        assertEquals(List.of(-1, 7), nestedValues(serialized, 8));
        assertEquals(List.of(-1, 7), nestedValues(serialized, 9));
    }

    @SuppressWarnings("unchecked")
    private static <ValueType> List<ValueType> nestedValues(DynamicMessage message, int fieldNumber) {
        DynamicMessage wrapper = (DynamicMessage) message.getField(message.getDescriptorForType().findFieldByNumber(fieldNumber));
        return (List<ValueType>) wrapper.getField(wrapper.getDescriptorForType().findFieldByNumber(1));
    }

    @Test
    public void preservesScalarAnnotationsOnParameterizedArrayComponents() throws Exception {
        RepeatedArrayEchoService service = new RepeatedArrayEchoService();

        RepeatedArrayMessage response = invokeArrayEcho(service, requestBytes());

        assertEquals(Long.valueOf(11L), service.request.fixed64Boxes[0].value);
        assertEquals(Long.valueOf(13L), service.request.fixed64Boxes[1].value);
        DynamicMessage serialized = DynamicMessage.parseFrom(arrayDescriptor(), serialize(response));
        assertEquals(List.of(11L, 13L), boxValues(serialized, 10));
    }

    @Test
    public void resolvesParameterizedArrayComponentsAgainstGenericParent() throws Exception {
        RepeatedArrayEchoService service = new RepeatedArrayEchoService();

        RepeatedArrayMessage response = invokeArrayEcho(service, requestBytes());

        assertSame(Fixed64Box[].class, service.request.inheritedBoxes.boxes.getClass());
        assertEquals(Long.valueOf(17L), service.request.inheritedBoxes.boxes[0].value);
        assertEquals(Long.valueOf(19L), response.inheritedBoxes.boxes[1].value);
        DynamicMessage serialized = DynamicMessage.parseFrom(arrayDescriptor(), serialize(response));
        DynamicMessage parent = (DynamicMessage) serialized.getField(serialized.getDescriptorForType().findFieldByNumber(11));
        assertEquals(List.of(17L, 19L), boxValues(parent, 1));
    }

    @SuppressWarnings("unchecked")
    private static List<Long> boxValues(DynamicMessage message, int fieldNumber) {
        List<DynamicMessage> boxes = (List<DynamicMessage>) message.getField(message.getDescriptorForType().findFieldByNumber(fieldNumber));
        return boxes.stream()
                .map(box -> (Long) box.getField(box.getDescriptorForType().findFieldByNumber(1)))
                .toList();
    }

    @Test
    public void preservesNestedScalarEncodingsInSingularAndListFields() throws Exception {
        RepeatedArrayEchoService service = new RepeatedArrayEchoService();
        byte[] request = requestBytes();
        DynamicMessage expected = DynamicMessage.parseFrom(arrayDescriptor(), request);

        RepeatedArrayMessage response = invokeArrayEcho(service, request);

        var parent = service.request.inheritedBoxes;
        assertEquals(Long.valueOf(23L), parent.single.value);
        assertEquals(Long.valueOf(29L), parent.fixedValues.get(0).value);
        assertEquals(Long.valueOf(31L), parent.fixedValues.get(1).value);
        assertEquals(Long.valueOf(37L), parent.nested.item.value);
        DynamicMessage actual = DynamicMessage.parseFrom(expected.getDescriptorForType(), serialize(response));
        assertEquals(expected, actual);
    }
}
