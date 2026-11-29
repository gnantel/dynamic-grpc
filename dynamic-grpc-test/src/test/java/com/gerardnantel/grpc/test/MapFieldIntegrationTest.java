package com.gerardnantel.grpc.test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import com.gerardnantel.grpc.test.generated.TestEnum;
import com.gerardnantel.grpc.test.generated.TestMessage;
import com.google.protobuf.ByteString;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;

/** Verifies map field mapping through the Spring gRPC server. */
public class MapFieldIntegrationTest extends SpringGrpcIntegrationTest {
    @Test
    public void shouldParseAndSerializeInt32KeyedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32ByInt32(map));
        assertEquals(map, response.getInt32ByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeSignedInt32KeyedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32BySignedInt32(map));
        assertEquals(map, response.getInt32BySignedInt32Map());
    }

    @Test
    public void shouldParseAndSerializeUnsignedInt32KeyedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32ByUnsignedInt32(map));
        assertEquals(map, response.getInt32ByUnsignedInt32Map());
    }

    @Test
    public void shouldParseAndSerializeInt64KeyedMap() {
        Map<Long, Integer> map = RandomValueGenerator.randomMap(Long.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32ByInt64(map));
        assertEquals(map, response.getInt32ByInt64Map());
    }

    @Test
    public void shouldParseAndSerializeSignedInt64KeyedMap() {
        Map<Long, Integer> map = RandomValueGenerator.randomMap(Long.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32BySignedInt64(map));
        assertEquals(map, response.getInt32BySignedInt64Map());
    }

    @Test
    public void shouldParseAndSerializeUnsignedInt64KeyedMap() {
        Map<Long, Integer> map = RandomValueGenerator.randomMap(Long.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32ByUnsignedInt64(map));
        assertEquals(map, response.getInt32ByUnsignedInt64Map());
    }

    @Test
    public void shouldParseAndSerializeBoolKeyedMap() {
        Map<Boolean, Integer> map = RandomValueGenerator.randomMap(Boolean.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32ByBool(map));
        assertEquals(map, response.getInt32ByBoolMap());
    }

    @Test
    public void shouldParseAndSerializeFixed64KeyedMap() {
        Map<Long, Integer> map = RandomValueGenerator.randomMap(Long.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32ByFixed64(map));
        assertEquals(map, response.getInt32ByFixed64Map());
    }

    @Test
    public void shouldParseAndSerializeSignedFixed64KeyedMap() {
        Map<Long, Integer> map = RandomValueGenerator.randomMap(Long.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32BySignedFixed64(map));
        assertEquals(map, response.getInt32BySignedFixed64Map());
    }

    @Test
    public void shouldParseAndSerializeStringKeyedMap() {
        Map<String, Integer> map = RandomValueGenerator.randomMap(String.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32ByString(map));
        assertEquals(map, response.getInt32ByStringMap());
    }

    @Test
    public void shouldParseAndSerializeFixed32KeyedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32ByFixed32(map));
        assertEquals(map, response.getInt32ByFixed32Map());
    }

    @Test
    public void shouldParseAndSerializeSignedFixed32KeyedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32BySignedFixed32(map));
        assertEquals(map, response.getInt32BySignedFixed32Map());
    }

    @Test
    public void shouldParseAndSerializeUnsignedInt32ValuedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllUnsignedInt32ByInt32(map));
        assertEquals(map, response.getUnsignedInt32ByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeSignedInt32ValuedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllSignedInt32ByInt32(map));
        assertEquals(map, response.getSignedInt32ByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeInt64ValuedMap() {
        Map<Integer, Long> map = RandomValueGenerator.randomMap(Integer.class, Long.class);
        TestMessage response = testUnary(newBuilder().putAllInt64ByInt32(map));
        assertEquals(map, response.getInt64ByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeUnsignedInt64ValuedMap() {
        Map<Integer, Long> map = RandomValueGenerator.randomMap(Integer.class, Long.class);
        TestMessage response = testUnary(newBuilder().putAllUnsignedInt64ByInt32(map));
        assertEquals(map, response.getUnsignedInt64ByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeSignedInt64ValuedMap() {
        Map<Integer, Long> map = RandomValueGenerator.randomMap(Integer.class, Long.class);
        TestMessage response = testUnary(newBuilder().putAllSignedInt64ByInt32(map));
        assertEquals(map, response.getSignedInt64ByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeBooleanValuedMap() {
        Map<Integer, Boolean> map = RandomValueGenerator.randomMap(Integer.class, Boolean.class);
        TestMessage response = testUnary(newBuilder().putAllBoolsByInt32(map));
        assertEquals(map, response.getBoolsByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeEnumValuedMap() {
        Map<Integer, TestEnum> map = RandomValueGenerator.randomMap(Integer.class, TestEnum.class);
        TestMessage response = testUnary(newBuilder().putAllEnumsByInt32(map));
        assertEquals(map, response.getEnumsByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeFixed64ValuedMap() {
        Map<Integer, Long> map = RandomValueGenerator.randomMap(Integer.class, Long.class);
        TestMessage response = testUnary(newBuilder().putAllFixed64ByInt32(map));
        assertEquals(map, response.getFixed64ByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeSignedFixed64ValuedMap() {
        Map<Integer, Long> map = RandomValueGenerator.randomMap(Integer.class, Long.class);
        TestMessage response = testUnary(newBuilder().putAllSignedFixed64ByInt32(map));
        assertEquals(map, response.getSignedFixed64ByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeDoubleValuedMap() {
        Map<Integer, Double> map = RandomValueGenerator.randomMap(Integer.class, Double.class);
        TestMessage response = testUnary(newBuilder().putAllDoublesByInt32(map));
        assertEquals(map, response.getDoublesByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeStringValuedMap() {
        Map<Integer, String> map = RandomValueGenerator.randomMap(Integer.class, String.class);
        TestMessage response = testUnary(newBuilder().putAllStringsByInt32(map));
        assertEquals(map, response.getStringsByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeByteArrayValuedMap() {
        Map<Integer, byte[]> map = RandomValueGenerator.randomMap(Integer.class, byte[].class);

        Map<Integer, ByteString> byteStringMap = new HashMap<>();
        for (Map.Entry<Integer, byte[]> entry : map.entrySet()) {
            byteStringMap.put(entry.getKey(), ByteString.copyFrom(entry.getValue()));
        }
        TestMessage response = testUnary(newBuilder().putAllBytesByInt32(byteStringMap));

        for (Map.Entry<Integer, byte[]> entry : map.entrySet()) {
            ByteString actual = response.getBytesByInt32Map().get(entry.getKey());
            assertArrayEquals(entry.getValue(), actual.toByteArray());
        }
    }

    @Test
    public void shouldParseAndSerializeFixed32ValuedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllFixed32ByInt32(map));
        assertEquals(map, response.getFixed32ByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeSignedFixed32ValuedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllSignedFixed32ByInt32(map));
        assertEquals(map, response.getSignedFixed32ByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeFloatValuedMap() {
        Map<Integer, Float> map = RandomValueGenerator.randomMap(Integer.class, Float.class);
        TestMessage response = testUnary(newBuilder().putAllFloatsByInt32(map));
        assertEquals(map, response.getFloatsByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeMessageValuedMap() {
        Map<Integer, TestMessage> map = RandomValueGenerator.randomMap(Integer.class, TestMessage.class);
        TestMessage response = testUnary(newBuilder().putAllMessagesByInt32(map));
        assertEquals(map, response.getMessagesByInt32Map());
    }
}
