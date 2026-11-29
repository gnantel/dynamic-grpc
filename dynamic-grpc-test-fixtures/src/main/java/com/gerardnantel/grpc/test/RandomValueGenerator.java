package com.gerardnantel.grpc.test;

import com.google.protobuf.ByteString;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.apache.commons.lang3.RandomStringUtils;

/**
 * Generates random scalar, collection, and map values for fixtures.
 */
public final class RandomValueGenerator {
    private static Random random = new Random();

    private RandomValueGenerator() {
    }

    public static void setRandom(Random random) {
        RandomValueGenerator.random = random;
    }

    static int randomInt() {
        return random.nextInt();
    }

    static int randomSignedInt() {
        return randomInt();
    }

    static int randomUnsignedInt() {
        return Math.abs(randomInt());
    }

    static long randomLong() {
        return random.nextLong();
    }

    static long randomSignedLong() {
        return randomLong();
    }

    static long randomUnsignedLong() {
        return Math.abs(randomLong());
    }

    static boolean randomBoolean() {
        return random.nextBoolean();
    }

    static <E extends Enum<E>> E randomEnum(Class<E> enumType) {
        E[] values = enumType.getEnumConstants();
        if (com.gerardnantel.grpc.test.generated.TestEnum.class.isAssignableFrom(enumType)) {
            return randomRecognizedProtobufEnumValue(values);
        }
        return values[random.nextInt(values.length)];
    }

    private static <E extends Enum<E>> E randomRecognizedProtobufEnumValue(E[] values) {
        return values[random.nextInt(
                values.length
                        - 1
        )];
    }

    static float randomFloat() {
        return random.nextFloat();
    }

    static double randomDouble() {
        return random.nextDouble();
    }

    static String randomString() {
        return RandomStringUtils.randomAlphanumeric(random.nextInt(20));
    }

    static byte[] randomBytes() {
        byte[] bytes = new byte[random.nextInt(20)];
        random.nextBytes(bytes);
        return bytes;
    }

    static ByteString randomByteString() {
        return ByteString.copyFrom(randomBytes());
    }

    static <T> List<T> randomList(Class<T> elementType) {
        return randomList(elementType, false);
    }

    static <T> List<T> randomList(Class<T> elementType, boolean unsigned) {
        int size = random.nextInt(20);
        List<T> list = new ArrayList<>(size);
        for (int i = 0; i < size; ++i) {
            list.add(random(elementType, unsigned));
        }
        return list;
    }

    @SuppressWarnings("unchecked")
    private static <T> T random(Class<T> type, boolean unsigned) {
        if (type == Integer.class) {
            if (unsigned) {
                return (T) (Integer) randomUnsignedInt();
            }
            return (T) (Integer) randomInt();
        } else if (type == Long.class) {
            if (unsigned) {
                return (T) (Long) randomUnsignedLong();
            }
            return (T) (Long) randomLong();
        } else if (type == Boolean.class) {
            return (T) (Boolean) randomBoolean();
        } else if (Enum.class.isAssignableFrom(type)) {
            return (T) randomEnum((Class<Enum>) type);
        } else if (type == Float.class) {
            return (T) (Float) randomFloat();
        } else if (type == Double.class) {
            return (T) (Double) randomDouble();
        } else if (type == String.class) {
            return (T) randomString();
        } else if (type == byte[].class) {
            return (T) randomBytes();
        } else if (type == ByteString.class) {
            return (T) randomByteString();
        } else if (type == com.gerardnantel.grpc.test.generated.TestMessage.class) {
            return (T) TestMessageFactory.randomClientMessage(false);
        } else if (type == TestMessage.class) {
            return (T) TestMessageFactory.randomServerMessage(false);
        }
        throw new IllegalArgumentException();
    }

    static <K, V> Map<K, V> randomMap(Class<K> keyType, Class<V> valueType) {
        return randomMap(keyType, valueType, false);
    }

    static <K, V> Map<K, V> randomMap(Class<K> keyType, Class<V> valueType, boolean keyUnsigned) {
        return randomMap(keyType, valueType, keyUnsigned, false);
    }

    static <K, V> Map<K, V> randomMap(Class<K> keyType, Class<V> valueType, boolean keyUnsigned, boolean valueUnsigned) {
        int size = random.nextInt(20);
        Map<K, V> map = new HashMap<>();
        for (int i = 0; i < size; ++i) {
            map.put(random(keyType, keyUnsigned), random(valueType, valueUnsigned));
        }
        return map;
    }
}
