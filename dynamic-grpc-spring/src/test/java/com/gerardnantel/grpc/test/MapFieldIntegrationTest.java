package com.gerardnantel.grpc.test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.gerardnantel.grpc.test.generated.TestEnum;
import com.gerardnantel.grpc.test.generated.TestMessage;
import com.google.protobuf.ByteString;
import io.grpc.StatusRuntimeException;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Verifies map field mapping through the Spring gRPC server.
 */
public class MapFieldIntegrationTest extends SpringGrpcIntegrationTest {
    @Test
    public void parsesAndSerializesInt32KeyedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32ByInt32(map));
        assertEquals(map, response.getInt32ByInt32Map());
    }

    @Test
    public void parsesAndSerializesSignedInt32KeyedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32BySignedInt32(map));
        assertEquals(map, response.getInt32BySignedInt32Map());
    }

    @Test
    public void parsesAndSerializesUnsignedInt32KeyedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32ByUnsignedInt32(map));
        assertEquals(map, response.getInt32ByUnsignedInt32Map());
    }

    @Test
    public void parsesAndSerializesInt64KeyedMap() {
        Map<Long, Integer> map = RandomValueGenerator.randomMap(Long.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32ByInt64(map));
        assertEquals(map, response.getInt32ByInt64Map());
    }

    @Test
    public void parsesAndSerializesSignedInt64KeyedMap() {
        Map<Long, Integer> map = RandomValueGenerator.randomMap(Long.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32BySignedInt64(map));
        assertEquals(map, response.getInt32BySignedInt64Map());
    }

    @Test
    public void parsesAndSerializesUnsignedInt64KeyedMap() {
        Map<Long, Integer> map = RandomValueGenerator.randomMap(Long.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32ByUnsignedInt64(map));
        assertEquals(map, response.getInt32ByUnsignedInt64Map());
    }

    @Test
    public void parsesAndSerializesBoolKeyedMap() {
        Map<Boolean, Integer> map = RandomValueGenerator.randomMap(Boolean.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32ByBool(map));
        assertEquals(map, response.getInt32ByBoolMap());
    }

    @Test
    public void parsesAndSerializesFixed64KeyedMap() {
        Map<Long, Integer> map = RandomValueGenerator.randomMap(Long.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32ByFixed64(map));
        assertEquals(map, response.getInt32ByFixed64Map());
    }

    @Test
    public void parsesAndSerializesSignedFixed64KeyedMap() {
        Map<Long, Integer> map = RandomValueGenerator.randomMap(Long.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32BySignedFixed64(map));
        assertEquals(map, response.getInt32BySignedFixed64Map());
    }

    @Test
    public void parsesAndSerializesStringKeyedMap() {
        Map<String, Integer> map = RandomValueGenerator.randomMap(String.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32ByString(map));
        assertEquals(map, response.getInt32ByStringMap());
    }

    @Test
    public void parsesAndSerializesFixed32KeyedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32ByFixed32(map));
        assertEquals(map, response.getInt32ByFixed32Map());
    }

    @Test
    public void parsesAndSerializesSignedFixed32KeyedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32BySignedFixed32(map));
        assertEquals(map, response.getInt32BySignedFixed32Map());
    }

    @Test
    public void parsesAndSerializesUnsignedInt32ValuedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllUnsignedInt32ByInt32(map));
        assertEquals(map, response.getUnsignedInt32ByInt32Map());
    }

    @Test
    public void parsesAndSerializesSignedInt32ValuedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllSignedInt32ByInt32(map));
        assertEquals(map, response.getSignedInt32ByInt32Map());
    }

    @Test
    public void parsesAndSerializesInt64ValuedMap() {
        Map<Integer, Long> map = RandomValueGenerator.randomMap(Integer.class, Long.class);
        TestMessage response = testUnary(newBuilder().putAllInt64ByInt32(map));
        assertEquals(map, response.getInt64ByInt32Map());
    }

    @Test
    public void parsesAndSerializesUnsignedInt64ValuedMap() {
        Map<Integer, Long> map = RandomValueGenerator.randomMap(Integer.class, Long.class);
        TestMessage response = testUnary(newBuilder().putAllUnsignedInt64ByInt32(map));
        assertEquals(map, response.getUnsignedInt64ByInt32Map());
    }

    @Test
    public void parsesAndSerializesSignedInt64ValuedMap() {
        Map<Integer, Long> map = RandomValueGenerator.randomMap(Integer.class, Long.class);
        TestMessage response = testUnary(newBuilder().putAllSignedInt64ByInt32(map));
        assertEquals(map, response.getSignedInt64ByInt32Map());
    }

    @Test
    public void parsesAndSerializesBooleanValuedMap() {
        Map<Integer, Boolean> map = RandomValueGenerator.randomMap(Integer.class, Boolean.class);
        TestMessage response = testUnary(newBuilder().putAllBoolsByInt32(map));
        assertEquals(map, response.getBoolsByInt32Map());
    }

    @Test
    public void rejectsEnumValuedMapWithoutSchema() {
        assertThrows(
                StatusRuntimeException.class,
                () -> testUnary(newBuilder().putEnumsByInt32(1, TestEnum.THIRD_VALUE))
        );
    }

    @Test
    public void parsesAndSerializesFixed64ValuedMap() {
        Map<Integer, Long> map = RandomValueGenerator.randomMap(Integer.class, Long.class);
        TestMessage response = testUnary(newBuilder().putAllFixed64ByInt32(map));
        assertEquals(map, response.getFixed64ByInt32Map());
    }

    @Test
    public void parsesAndSerializesSignedFixed64ValuedMap() {
        Map<Integer, Long> map = RandomValueGenerator.randomMap(Integer.class, Long.class);
        TestMessage response = testUnary(newBuilder().putAllSignedFixed64ByInt32(map));
        assertEquals(map, response.getSignedFixed64ByInt32Map());
    }

    @Test
    public void parsesAndSerializesDoubleValuedMap() {
        Map<Integer, Double> map = RandomValueGenerator.randomMap(Integer.class, Double.class);
        TestMessage response = testUnary(newBuilder().putAllDoublesByInt32(map));
        assertEquals(map, response.getDoublesByInt32Map());
    }

    @Test
    public void parsesAndSerializesStringValuedMap() {
        Map<Integer, String> map = RandomValueGenerator.randomMap(Integer.class, String.class);
        TestMessage response = testUnary(newBuilder().putAllStringsByInt32(map));
        assertEquals(map, response.getStringsByInt32Map());
    }

    @Test
    public void parsesAndSerializesByteArrayValuedMap() {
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
    public void parsesAndSerializesFixed32ValuedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllFixed32ByInt32(map));
        assertEquals(map, response.getFixed32ByInt32Map());
    }

    @Test
    public void parsesAndSerializesSignedFixed32ValuedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllSignedFixed32ByInt32(map));
        assertEquals(map, response.getSignedFixed32ByInt32Map());
    }

    @Test
    public void parsesAndSerializesFloatValuedMap() {
        Map<Integer, Float> map = RandomValueGenerator.randomMap(Integer.class, Float.class);
        TestMessage response = testUnary(newBuilder().putAllFloatsByInt32(map));
        assertEquals(map, response.getFloatsByInt32Map());
    }

    @Test
    public void parsesAndSerializesMessageValuedMap() {
        Map<Integer, TestMessage> map = Map.of(RandomValueGenerator.randomInt(), enumFreeMessage());
        TestMessage response = testUnary(newBuilder().putAllMessagesByInt32(map));
        assertEquals(map, response.getMessagesByInt32Map());
    }

    private static TestMessage enumFreeMessage() {
        return TestMessageFactory.randomClientMessage()
                .toBuilder()
                .clearEnumField()
                .clearEnumList()
                .clearEnumsByInt32()
                .clearMessageField()
                .clearMessageList()
                .clearMessagesByInt32()
                .build();
    }
}
