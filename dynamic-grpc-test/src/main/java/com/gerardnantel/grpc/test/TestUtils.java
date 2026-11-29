package com.gerardnantel.grpc.test;

import com.google.protobuf.ByteString;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.test.util.ReflectionTestUtils;

/** Creates randomized generated and dynamically mapped messages for tests and benchmarks. */
public class TestUtils {
    private static Random rand = new Random();

    public static com.gerardnantel.grpc.test.generated.TestMessage randomClientMessage() {
        return randomClientMessage(true);
    }

    private static com.gerardnantel.grpc.test.generated.TestMessage randomClientMessage(boolean allowRecursion) {
        com.gerardnantel.grpc.test.generated.TestMessage.Builder builder =
                com.gerardnantel.grpc.test.generated.TestMessage.newBuilder();
        builder.setInt32Field(TestUtils.randomInt())
                .setUnsignedInt32Field(TestUtils.randomUnsignedInt())
                .setSignedInt32Field(TestUtils.randomSignedInt())
                .setInt64Field(TestUtils.randomLong())
                .setUnsignedInt64Field(TestUtils.randomUnsignedLong())
                .setSignedInt64Field(TestUtils.randomSignedLong())
                .setBoolField(TestUtils.randomBoolean())
                .setEnumField(TestUtils.randomEnum(com.gerardnantel.grpc.test.generated.TestEnum.class))
                .setFixed64Field(TestUtils.randomLong())
                .setSignedFixed64Field(TestUtils.randomSignedLong())
                .setDoubleField(TestUtils.randomDouble())
                .setStringField(TestUtils.randomString())
                .setBytesField(TestUtils.randomByteString())
                .setFixed32Field(TestUtils.randomInt())
                .setSignedFixed32Field(TestUtils.randomSignedInt())
                .setFloatField(TestUtils.randomFloat());
        if (allowRecursion) {
            builder.setMessageField(randomClientMessage(false));
        }

        builder.addAllInt32List(TestUtils.randomList(Integer.class))
                .addAllUnsignedInt32List(TestUtils.randomList(Integer.class, true))
                .addAllSignedInt32List(TestUtils.randomList(Integer.class))
                .addAllInt64List(TestUtils.randomList(Long.class))
                .addAllUnsignedInt64List(TestUtils.randomList(Long.class, true))
                .addAllSignedInt64List(TestUtils.randomList(Long.class))
                .addAllBoolList(TestUtils.randomList(Boolean.class))
                .addAllEnumList(TestUtils.randomList(com.gerardnantel.grpc.test.generated.TestEnum.class))
                .addAllFixed64List(TestUtils.randomList(Long.class))
                .addAllSignedFixed64List(TestUtils.randomList(Long.class))
                .addAllDoubleList(TestUtils.randomList(Double.class))
                .addAllStringList(TestUtils.randomList(String.class))
                .addAllBytesList(TestUtils.randomList(ByteString.class))
                .addAllFixed32List(TestUtils.randomList(Integer.class))
                .addAllSignedFixed32List(TestUtils.randomList(Integer.class))
                .addAllFloatList(TestUtils.randomList(Float.class));

        if (allowRecursion) {
            builder.addAllMessageList(TestUtils.randomList(com.gerardnantel.grpc.test.generated.TestMessage.class));
        }

        builder.putAllInt32ByInt32(TestUtils.randomMap(Integer.class, Integer.class))
                .putAllInt32ByUnsignedInt32(TestUtils.randomMap(Integer.class, Integer.class, true))
                .putAllInt32BySignedInt32(TestUtils.randomMap(Integer.class, Integer.class))
                .putAllInt32ByInt64(TestUtils.randomMap(Long.class, Integer.class))
                .putAllInt32ByUnsignedInt64(TestUtils.randomMap(Long.class, Integer.class, true))
                .putAllInt32BySignedInt64(TestUtils.randomMap(Long.class, Integer.class))
                .putAllInt32ByBool(TestUtils.randomMap(Boolean.class, Integer.class))
                .putAllInt32ByFixed64(TestUtils.randomMap(Long.class, Integer.class))
                .putAllInt32BySignedFixed64(TestUtils.randomMap(Long.class, Integer.class))
                .putAllInt32ByString(TestUtils.randomMap(String.class, Integer.class))
                .putAllInt32ByFixed32(TestUtils.randomMap(Integer.class, Integer.class))
                .putAllInt32BySignedFixed32(TestUtils.randomMap(Integer.class, Integer.class));

        builder.putAllUnsignedInt32ByInt32(TestUtils.randomMap(Integer.class, Integer.class, false, true))
                .putAllSignedInt32ByInt32(TestUtils.randomMap(Integer.class, Integer.class))
                .putAllInt64ByInt32(TestUtils.randomMap(Integer.class, Long.class))
                .putAllUnsignedInt64ByInt32(TestUtils.randomMap(Integer.class, Long.class, false, true))
                .putAllSignedInt64ByInt32(TestUtils.randomMap(Integer.class, Long.class))
                .putAllBoolsByInt32(TestUtils.randomMap(Integer.class, Boolean.class))
                .putAllEnumsByInt32(
                        TestUtils.randomMap(Integer.class, com.gerardnantel.grpc.test.generated.TestEnum.class))
                .putAllFixed64ByInt32(TestUtils.randomMap(Integer.class, Long.class))
                .putAllSignedFixed64ByInt32(TestUtils.randomMap(Integer.class, Long.class))
                .putAllDoublesByInt32(TestUtils.randomMap(Integer.class, Double.class))
                .putAllStringsByInt32(TestUtils.randomMap(Integer.class, String.class))
                .putAllBytesByInt32(TestUtils.randomMap(Integer.class, ByteString.class))
                .putAllFixed32ByInt32(TestUtils.randomMap(Integer.class, Integer.class))
                .putAllSignedFixed32ByInt32(TestUtils.randomMap(Integer.class, Integer.class))
                .putAllFloatsByInt32(TestUtils.randomMap(Integer.class, Float.class));

        if (allowRecursion) {
            builder.putAllMessagesByInt32(
                    TestUtils.randomMap(Integer.class, com.gerardnantel.grpc.test.generated.TestMessage.class));
        }

        return builder.build();
    }

    public static TestMessage randomServerMessage() {
        return randomServerMessage(true);
    }

    private static TestMessage randomServerMessage(boolean allowRecursion) {
        TestMessage testMessage = new TestMessage();

        set(testMessage, "int32Field", randomInt());
        set(testMessage, "unsignedInt32Field", randomUnsignedInt());
        set(testMessage, "signedInt32Field", randomSignedInt());
        set(testMessage, "int64Field", randomLong());
        set(testMessage, "unsignedInt64Field", randomUnsignedLong());
        set(testMessage, "signedInt64Field", randomSignedLong());
        set(testMessage, "boolField", randomBoolean());
        set(testMessage, "enumField", randomEnum(TestEnum.class));
        set(testMessage, "fixed64Field", randomLong());
        set(testMessage, "signedFixed64Field", randomSignedLong());
        set(testMessage, "doubleField", randomDouble());
        set(testMessage, "stringField", randomString());
        set(testMessage, "bytesField", randomBytes());
        set(testMessage, "fixed32Field", randomInt());
        set(testMessage, "signedFixed32Field", randomSignedInt());
        set(testMessage, "floatField", randomFloat());
        if (allowRecursion) {
            set(testMessage, "messageField", randomServerMessage(false));
        }

        set(testMessage, "int32List", randomList(Integer.class));
        set(testMessage, "unsignedInt32List", randomList(Integer.class, true));
        set(testMessage, "signedInt32List", randomList(Integer.class));
        set(testMessage, "int64List", randomList(Long.class));
        set(testMessage, "unsignedInt64List", randomList(Long.class, true));
        set(testMessage, "signedInt64List", randomList(Long.class));
        set(testMessage, "boolList", randomList(Boolean.class));
        set(testMessage, "enumList", randomList(TestEnum.class));
        set(testMessage, "fixed64List", randomList(Long.class));
        set(testMessage, "signedFixed64List", randomList(Long.class));
        set(testMessage, "doubleList", randomList(Double.class));
        set(testMessage, "stringList", randomList(String.class));
        set(testMessage, "bytesList", randomList(byte[].class));
        set(testMessage, "fixed32List", randomList(Integer.class));
        set(testMessage, "signedFixed32List", randomList(Integer.class));
        set(testMessage, "floatList", randomList(Float.class));
        if (allowRecursion) {
            set(testMessage, "messageList", randomList(TestMessage.class));
        }

        set(testMessage, "int32ByInt32", randomMap(Integer.class, Integer.class));
        set(testMessage, "int32ByUnsignedInt32", randomMap(Integer.class, Integer.class, true));
        set(testMessage, "int32BySignedInt32", randomMap(Integer.class, Integer.class));
        set(testMessage, "int32ByInt64", randomMap(Long.class, Integer.class));
        set(testMessage, "int32ByUnsignedInt64", randomMap(Long.class, Integer.class, true));
        set(testMessage, "int32BySignedInt64", randomMap(Long.class, Integer.class));
        set(testMessage, "int32ByBool", randomMap(Boolean.class, Integer.class));
        set(testMessage, "int32ByFixed64", randomMap(Long.class, Integer.class));
        set(testMessage, "int32BySignedFixed64", randomMap(Long.class, Integer.class));
        set(testMessage, "int32ByString", randomMap(String.class, Integer.class));
        set(testMessage, "int32ByFixed32", randomMap(Long.class, Integer.class));
        set(testMessage, "int32BySignedFixed32", randomMap(Long.class, Integer.class));

        set(testMessage, "unsignedInt32ByInt32", randomMap(Integer.class, Integer.class, false, true));
        set(testMessage, "signedInt32ByInt32", randomMap(Integer.class, Integer.class));
        set(testMessage, "int64ByInt32", randomMap(Integer.class, Long.class));
        set(testMessage, "unsignedInt64ByInt32", randomMap(Integer.class, Long.class, false, true));
        set(testMessage, "signedInt64ByInt32", randomMap(Integer.class, Long.class));
        set(testMessage, "boolsByInt32", randomMap(Integer.class, Boolean.class));
        set(testMessage, "enumsByInt32", randomMap(Integer.class, TestEnum.class));
        set(testMessage, "fixed64ByInt32", randomMap(Integer.class, Long.class));
        set(testMessage, "signedFixed64ByInt32", randomMap(Integer.class, Long.class));
        set(testMessage, "doublesByInt32", randomMap(Integer.class, Double.class));
        set(testMessage, "stringsByInt32", randomMap(Integer.class, String.class));
        set(testMessage, "bytesByInt32", randomMap(Integer.class, byte[].class));
        set(testMessage, "fixed32ByInt32", randomMap(Integer.class, Integer.class));
        set(testMessage, "signedFixed32ByInt32", randomMap(Integer.class, Integer.class));
        set(testMessage, "floatsByInt32", randomMap(Integer.class, Float.class));

        if (allowRecursion) {
            set(testMessage, "messagesByInt32", randomMap(Integer.class, TestMessage.class));
        }

        return testMessage;
    }

    public static int randomInt() {
        return rand.nextInt();
    }

    public static int randomSignedInt() {
        return randomInt();
    }

    public static int randomUnsignedInt() {
        return Math.abs(randomInt());
    }

    public static long randomLong() {
        return rand.nextLong();
    }

    public static long randomSignedLong() {
        return randomLong();
    }

    public static long randomUnsignedLong() {
        return Math.abs(randomLong());
    }

    public static boolean randomBoolean() {
        return rand.nextBoolean();
    }

    public static <E extends Enum<E>> E randomEnum(Class<E> enumType) {
        E[] values = enumType.getEnumConstants();
        // TestEnum will get an automatic UNRECOGNIZED value with ordinal -1 which we don't want.
        if (com.gerardnantel.grpc.test.generated.TestEnum.class.isAssignableFrom(enumType)) {
            return values[rand.nextInt(values.length - 1)];
        } else {
            return values[rand.nextInt(values.length)];
        }
    }

    public static float randomFloat() {
        return rand.nextFloat();
    }

    public static double randomDouble() {
        return rand.nextDouble();
    }

    public static String randomString() {
        return RandomStringUtils.randomAlphanumeric(rand.nextInt(20));
    }

    public static byte[] randomBytes() {
        byte[] bytes = new byte[rand.nextInt(20)];
        rand.nextBytes(bytes);
        return bytes;
    }

    public static ByteString randomByteString() {
        return ByteString.copyFrom(randomBytes());
    }

    public static <T> List<T> randomList(Class<T> elementType) {
        return randomList(elementType, false);
    }

    public static <T> List<T> randomList(Class<T> elementType, boolean unsigned) {
        int size = rand.nextInt(20);
        List<T> list = new ArrayList<>(size);
        for (int i = 0; i < size; ++i) {
            list.add(random(elementType, unsigned));
        }
        return list;
    }

    public static <K, V> Map<K, V> randomMap(Class<K> keyType, Class<V> valueType) {
        return randomMap(keyType, valueType, false);
    }

    public static <K, V> Map<K, V> randomMap(Class<K> keyType, Class<V> valueType, boolean keyUnsigned) {
        return randomMap(keyType, valueType, keyUnsigned, false);
    }

    public static <K, V> Map<K, V> randomMap(
            Class<K> keyType, Class<V> valueType, boolean keyUnsigned, boolean valueUnsigned) {
        int size = rand.nextInt(20);
        Map<K, V> map = new HashMap<>();
        for (int i = 0; i < size; ++i) {
            map.put(random(keyType, keyUnsigned), random(valueType, valueUnsigned));
        }
        return map;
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
            return (T) randomClientMessage(false);
        } else if (type == TestMessage.class) {
            return (T) randomServerMessage(false);
        }
        throw new IllegalArgumentException();
    }

    private static <T> void set(TestMessage testMessage, String fieldName, T value) {
        ReflectionTestUtils.setField(testMessage, fieldName, value);
    }

    public static void setRandom(Random random) {
        rand = random;
    }
}
