package com.gerardnantel.grpc.test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import com.gerardnantel.grpc.test.generated.TestEnum;
import com.gerardnantel.grpc.test.generated.TestMessage;
import com.google.protobuf.ByteString;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.Test;

/** Verifies repeated field mapping through the Spring gRPC server. */
public class RepeatedFieldIntegrationTest extends SpringGrpcIntegrationTest {
    @Test
    public void parsesAndSerializesInt32List() {
        List<Integer> list = RandomValueGenerator.randomList(Integer.class);
        TestMessage response = testUnary(newBuilder().addAllInt32List(list));
        assertEquals(list, response.getInt32ListList());
    }

    @Test
    public void parsesAndSerializesSignedInt32List() {
        List<Integer> list = RandomValueGenerator.randomList(Integer.class);
        TestMessage response = testUnary(newBuilder().addAllSignedInt32List(list));
        assertEquals(list, response.getSignedInt32ListList());
    }

    @Test
    public void parsesAndSerializesUnsignedInt32List() {
        List<Integer> list = RandomValueGenerator.randomList(Integer.class, true);
        TestMessage response = testUnary(newBuilder().addAllUnsignedInt32List(list));
        assertEquals(list, response.getUnsignedInt32ListList());
    }

    @Test
    public void parsesAndSerializesInt64List() {
        List<Long> list = RandomValueGenerator.randomList(Long.class);
        TestMessage response = testUnary(newBuilder().addAllInt64List(list));
        assertEquals(list, response.getInt64ListList());
    }

    @Test
    public void parsesAndSerializesSignedInt64List() {
        List<Long> list = RandomValueGenerator.randomList(Long.class);
        TestMessage response = testUnary(newBuilder().addAllSignedInt64List(list));
        assertEquals(list, response.getSignedInt64ListList());
    }

    @Test
    public void parsesAndSerializesUnsignedInt64List() {
        List<Long> list = RandomValueGenerator.randomList(Long.class, true);
        TestMessage response = testUnary(newBuilder().addAllUnsignedInt64List(list));
        assertEquals(list, response.getUnsignedInt64ListList());
    }

    @Test
    public void parsesAndSerializesBooleanList() {
        List<Boolean> list = RandomValueGenerator.randomList(Boolean.class);
        TestMessage response = testUnary(newBuilder().addAllBoolList(list));
        assertEquals(list, response.getBoolListList());
    }

    @Test
    public void parsesAndSerializesEnumList() {
        List<TestEnum> list = RandomValueGenerator.randomList(TestEnum.class);
        TestMessage response = testUnary(newBuilder().addAllEnumList(list));
        assertEquals(list, response.getEnumListList());
    }

    @Test
    public void parsesAndSerializesFixed64List() {
        List<Long> list = RandomValueGenerator.randomList(Long.class);
        TestMessage response = testUnary(newBuilder().addAllFixed64List(list));
        assertEquals(list, response.getFixed64ListList());
    }

    @Test
    public void parsesAndSerializesSignedFixed64List() {
        List<Long> list = RandomValueGenerator.randomList(Long.class);
        TestMessage response = testUnary(newBuilder().addAllSignedFixed64List(list));
        assertEquals(list, response.getSignedFixed64ListList());
    }

    @Test
    public void parsesAndSerializesDoubleList() {
        List<Double> list = RandomValueGenerator.randomList(Double.class);
        TestMessage response = testUnary(newBuilder().addAllDoubleList(list));
        assertEquals(list, response.getDoubleListList());
    }

    @Test
    public void parsesAndSerializesStringList() {
        List<String> list = RandomValueGenerator.randomList(String.class);
        TestMessage response = testUnary(newBuilder().addAllStringList(list));
        assertEquals(list, response.getStringListList());
    }

    @Test
    public void parsesAndSerializesBytesList() {
        List<byte[]> list = RandomValueGenerator.randomList(byte[].class);
        TestMessage response = testUnary(
                newBuilder().addAllBytesList(
                        list.stream()
                                .map(ByteString::copyFrom)
                                .collect(Collectors.toList())
                )
        );
        for (int i = 0; i < list.size(); ++i) {
            assertArrayEquals(
                    list.get(i),
                    response.getBytesListList()
                            .get(i)
                            .toByteArray()
            );
        }
    }

    @Test
    public void parsesAndSerializesFixed32List() {
        List<Integer> list = RandomValueGenerator.randomList(Integer.class);
        TestMessage response = testUnary(newBuilder().addAllFixed32List(list));
        assertEquals(list, response.getFixed32ListList());
    }

    @Test
    public void parsesAndSerializesSignedFixed32List() {
        List<Integer> list = RandomValueGenerator.randomList(Integer.class);
        TestMessage response = testUnary(newBuilder().addAllSignedFixed32List(list));
        assertEquals(list, response.getSignedFixed32ListList());
    }

    @Test
    public void parsesAndSerializesFloatList() {
        List<Float> list = RandomValueGenerator.randomList(Float.class);
        TestMessage response = testUnary(newBuilder().addAllFloatList(list));
        assertEquals(list, response.getFloatListList());
    }
}
