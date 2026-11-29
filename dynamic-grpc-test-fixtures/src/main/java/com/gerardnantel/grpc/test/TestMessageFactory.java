package com.gerardnantel.grpc.test;

import static com.gerardnantel.grpc.test.RandomValueGenerator.*;

import com.google.protobuf.ByteString;
import org.springframework.test.util.ReflectionTestUtils;

/** Creates equivalent generated and dynamically mapped message fixtures. */
public final class TestMessageFactory {
    private TestMessageFactory() {}

    public static com.gerardnantel.grpc.test.generated.TestMessage randomClientMessage() {
        return randomClientMessage(true);
    }

    static com.gerardnantel.grpc.test.generated.TestMessage randomClientMessage(boolean allowRecursion) {
        com.gerardnantel.grpc.test.generated.TestMessage.Builder builder =
                com.gerardnantel.grpc.test.generated.TestMessage.newBuilder();
        addClientScalarFields(builder, allowRecursion);
        addClientListFields(builder, allowRecursion);
        addClientMapFields(builder, allowRecursion);

        return builder.build();
    }

    private static void addClientScalarFields(
            com.gerardnantel.grpc.test.generated.TestMessage.Builder builder, boolean allowRecursion) {
        builder.setInt32Field(RandomValueGenerator.randomInt())
                .setUnsignedInt32Field(RandomValueGenerator.randomUnsignedInt())
                .setSignedInt32Field(RandomValueGenerator.randomSignedInt())
                .setInt64Field(RandomValueGenerator.randomLong())
                .setUnsignedInt64Field(RandomValueGenerator.randomUnsignedLong())
                .setSignedInt64Field(RandomValueGenerator.randomSignedLong())
                .setBoolField(RandomValueGenerator.randomBoolean())
                .setEnumField(RandomValueGenerator.randomEnum(com.gerardnantel.grpc.test.generated.TestEnum.class))
                .setFixed64Field(RandomValueGenerator.randomLong())
                .setSignedFixed64Field(RandomValueGenerator.randomSignedLong())
                .setDoubleField(RandomValueGenerator.randomDouble())
                .setStringField(RandomValueGenerator.randomString())
                .setBytesField(RandomValueGenerator.randomByteString())
                .setFixed32Field(RandomValueGenerator.randomInt())
                .setSignedFixed32Field(RandomValueGenerator.randomSignedInt())
                .setFloatField(RandomValueGenerator.randomFloat());
        if (allowRecursion) {
            builder.setMessageField(randomClientMessage(false));
        }
    }

    private static void addClientListFields(
            com.gerardnantel.grpc.test.generated.TestMessage.Builder builder, boolean allowRecursion) {
        builder.addAllInt32List(RandomValueGenerator.randomList(Integer.class))
                .addAllUnsignedInt32List(RandomValueGenerator.randomList(Integer.class, true))
                .addAllSignedInt32List(RandomValueGenerator.randomList(Integer.class))
                .addAllInt64List(RandomValueGenerator.randomList(Long.class))
                .addAllUnsignedInt64List(RandomValueGenerator.randomList(Long.class, true))
                .addAllSignedInt64List(RandomValueGenerator.randomList(Long.class))
                .addAllBoolList(RandomValueGenerator.randomList(Boolean.class))
                .addAllEnumList(RandomValueGenerator.randomList(com.gerardnantel.grpc.test.generated.TestEnum.class))
                .addAllFixed64List(RandomValueGenerator.randomList(Long.class))
                .addAllSignedFixed64List(RandomValueGenerator.randomList(Long.class))
                .addAllDoubleList(RandomValueGenerator.randomList(Double.class))
                .addAllStringList(RandomValueGenerator.randomList(String.class))
                .addAllBytesList(RandomValueGenerator.randomList(ByteString.class))
                .addAllFixed32List(RandomValueGenerator.randomList(Integer.class))
                .addAllSignedFixed32List(RandomValueGenerator.randomList(Integer.class))
                .addAllFloatList(RandomValueGenerator.randomList(Float.class));

        if (allowRecursion) {
            builder.addAllMessageList(
                    RandomValueGenerator.randomList(com.gerardnantel.grpc.test.generated.TestMessage.class));
        }
    }

    private static void addClientMapFields(
            com.gerardnantel.grpc.test.generated.TestMessage.Builder builder, boolean allowRecursion) {
        builder.putAllInt32ByInt32(RandomValueGenerator.randomMap(Integer.class, Integer.class))
                .putAllInt32ByUnsignedInt32(RandomValueGenerator.randomMap(Integer.class, Integer.class, true))
                .putAllInt32BySignedInt32(RandomValueGenerator.randomMap(Integer.class, Integer.class))
                .putAllInt32ByInt64(RandomValueGenerator.randomMap(Long.class, Integer.class))
                .putAllInt32ByUnsignedInt64(RandomValueGenerator.randomMap(Long.class, Integer.class, true))
                .putAllInt32BySignedInt64(RandomValueGenerator.randomMap(Long.class, Integer.class))
                .putAllInt32ByBool(RandomValueGenerator.randomMap(Boolean.class, Integer.class))
                .putAllInt32ByFixed64(RandomValueGenerator.randomMap(Long.class, Integer.class))
                .putAllInt32BySignedFixed64(RandomValueGenerator.randomMap(Long.class, Integer.class))
                .putAllInt32ByString(RandomValueGenerator.randomMap(String.class, Integer.class))
                .putAllInt32ByFixed32(RandomValueGenerator.randomMap(Integer.class, Integer.class))
                .putAllInt32BySignedFixed32(RandomValueGenerator.randomMap(Integer.class, Integer.class));

        builder.putAllUnsignedInt32ByInt32(RandomValueGenerator.randomMap(Integer.class, Integer.class, false, true))
                .putAllSignedInt32ByInt32(RandomValueGenerator.randomMap(Integer.class, Integer.class))
                .putAllInt64ByInt32(RandomValueGenerator.randomMap(Integer.class, Long.class))
                .putAllUnsignedInt64ByInt32(RandomValueGenerator.randomMap(Integer.class, Long.class, false, true))
                .putAllSignedInt64ByInt32(RandomValueGenerator.randomMap(Integer.class, Long.class))
                .putAllBoolsByInt32(RandomValueGenerator.randomMap(Integer.class, Boolean.class))
                .putAllEnumsByInt32(RandomValueGenerator.randomMap(
                        Integer.class, com.gerardnantel.grpc.test.generated.TestEnum.class))
                .putAllFixed64ByInt32(RandomValueGenerator.randomMap(Integer.class, Long.class))
                .putAllSignedFixed64ByInt32(RandomValueGenerator.randomMap(Integer.class, Long.class))
                .putAllDoublesByInt32(RandomValueGenerator.randomMap(Integer.class, Double.class))
                .putAllStringsByInt32(RandomValueGenerator.randomMap(Integer.class, String.class))
                .putAllBytesByInt32(RandomValueGenerator.randomMap(Integer.class, ByteString.class))
                .putAllFixed32ByInt32(RandomValueGenerator.randomMap(Integer.class, Integer.class))
                .putAllSignedFixed32ByInt32(RandomValueGenerator.randomMap(Integer.class, Integer.class))
                .putAllFloatsByInt32(RandomValueGenerator.randomMap(Integer.class, Float.class));

        if (allowRecursion) {
            builder.putAllMessagesByInt32(RandomValueGenerator.randomMap(
                    Integer.class, com.gerardnantel.grpc.test.generated.TestMessage.class));
        }
    }

    static TestMessage randomServerMessage(boolean allowRecursion) {
        TestMessage testMessage = new TestMessage();

        addServerScalarFields(testMessage, allowRecursion);
        addServerListFields(testMessage, allowRecursion);
        addServerMapFields(testMessage, allowRecursion);

        return testMessage;
    }

    private static void addServerScalarFields(TestMessage testMessage, boolean allowRecursion) {
        setServerMessageField(testMessage, "int32Field", randomInt());
        setServerMessageField(testMessage, "unsignedInt32Field", randomUnsignedInt());
        setServerMessageField(testMessage, "signedInt32Field", randomSignedInt());
        setServerMessageField(testMessage, "int64Field", randomLong());
        setServerMessageField(testMessage, "unsignedInt64Field", randomUnsignedLong());
        setServerMessageField(testMessage, "signedInt64Field", randomSignedLong());
        setServerMessageField(testMessage, "boolField", randomBoolean());
        setServerMessageField(testMessage, "enumField", randomEnum(TestEnum.class));
        setServerMessageField(testMessage, "fixed64Field", randomLong());
        setServerMessageField(testMessage, "signedFixed64Field", randomSignedLong());
        setServerMessageField(testMessage, "doubleField", randomDouble());
        setServerMessageField(testMessage, "stringField", randomString());
        setServerMessageField(testMessage, "bytesField", randomBytes());
        setServerMessageField(testMessage, "fixed32Field", randomInt());
        setServerMessageField(testMessage, "signedFixed32Field", randomSignedInt());
        setServerMessageField(testMessage, "floatField", randomFloat());
        if (allowRecursion) {
            setServerMessageField(testMessage, "messageField", randomServerMessage(false));
        }
    }

    private static void addServerListFields(TestMessage testMessage, boolean allowRecursion) {
        setServerMessageField(testMessage, "int32List", randomList(Integer.class));
        setServerMessageField(testMessage, "unsignedInt32List", randomList(Integer.class, true));
        setServerMessageField(testMessage, "signedInt32List", randomList(Integer.class));
        setServerMessageField(testMessage, "int64List", randomList(Long.class));
        setServerMessageField(testMessage, "unsignedInt64List", randomList(Long.class, true));
        setServerMessageField(testMessage, "signedInt64List", randomList(Long.class));
        setServerMessageField(testMessage, "boolList", randomList(Boolean.class));
        setServerMessageField(testMessage, "enumList", randomList(TestEnum.class));
        setServerMessageField(testMessage, "fixed64List", randomList(Long.class));
        setServerMessageField(testMessage, "signedFixed64List", randomList(Long.class));
        setServerMessageField(testMessage, "doubleList", randomList(Double.class));
        setServerMessageField(testMessage, "stringList", randomList(String.class));
        setServerMessageField(testMessage, "bytesList", randomList(byte[].class));
        setServerMessageField(testMessage, "fixed32List", randomList(Integer.class));
        setServerMessageField(testMessage, "signedFixed32List", randomList(Integer.class));
        setServerMessageField(testMessage, "floatList", randomList(Float.class));
        if (allowRecursion) {
            setServerMessageField(testMessage, "messageList", randomList(TestMessage.class));
        }
    }

    private static void addServerMapFields(TestMessage testMessage, boolean allowRecursion) {
        setServerMessageField(testMessage, "int32ByInt32", randomMap(Integer.class, Integer.class));
        setServerMessageField(testMessage, "int32ByUnsignedInt32", randomMap(Integer.class, Integer.class, true));
        setServerMessageField(testMessage, "int32BySignedInt32", randomMap(Integer.class, Integer.class));
        setServerMessageField(testMessage, "int32ByInt64", randomMap(Long.class, Integer.class));
        setServerMessageField(testMessage, "int32ByUnsignedInt64", randomMap(Long.class, Integer.class, true));
        setServerMessageField(testMessage, "int32BySignedInt64", randomMap(Long.class, Integer.class));
        setServerMessageField(testMessage, "int32ByBool", randomMap(Boolean.class, Integer.class));
        setServerMessageField(testMessage, "int32ByFixed64", randomMap(Long.class, Integer.class));
        setServerMessageField(testMessage, "int32BySignedFixed64", randomMap(Long.class, Integer.class));
        setServerMessageField(testMessage, "int32ByString", randomMap(String.class, Integer.class));
        setServerMessageField(testMessage, "int32ByFixed32", randomMap(Long.class, Integer.class));
        setServerMessageField(testMessage, "int32BySignedFixed32", randomMap(Long.class, Integer.class));

        setServerMessageField(
                testMessage, "unsignedInt32ByInt32", randomMap(Integer.class, Integer.class, false, true));
        setServerMessageField(testMessage, "signedInt32ByInt32", randomMap(Integer.class, Integer.class));
        setServerMessageField(testMessage, "int64ByInt32", randomMap(Integer.class, Long.class));
        setServerMessageField(testMessage, "unsignedInt64ByInt32", randomMap(Integer.class, Long.class, false, true));
        setServerMessageField(testMessage, "signedInt64ByInt32", randomMap(Integer.class, Long.class));
        setServerMessageField(testMessage, "boolsByInt32", randomMap(Integer.class, Boolean.class));
        setServerMessageField(testMessage, "enumsByInt32", randomMap(Integer.class, TestEnum.class));
        setServerMessageField(testMessage, "fixed64ByInt32", randomMap(Integer.class, Long.class));
        setServerMessageField(testMessage, "signedFixed64ByInt32", randomMap(Integer.class, Long.class));
        setServerMessageField(testMessage, "doublesByInt32", randomMap(Integer.class, Double.class));
        setServerMessageField(testMessage, "stringsByInt32", randomMap(Integer.class, String.class));
        setServerMessageField(testMessage, "bytesByInt32", randomMap(Integer.class, byte[].class));
        setServerMessageField(testMessage, "fixed32ByInt32", randomMap(Integer.class, Integer.class));
        setServerMessageField(testMessage, "signedFixed32ByInt32", randomMap(Integer.class, Integer.class));
        setServerMessageField(testMessage, "floatsByInt32", randomMap(Integer.class, Float.class));

        if (allowRecursion) {
            setServerMessageField(testMessage, "messagesByInt32", randomMap(Integer.class, TestMessage.class));
        }
    }

    private static <T> void setServerMessageField(TestMessage testMessage, String fieldName, T value) {
        ReflectionTestUtils.setField(testMessage, fieldName, value);
    }
}
