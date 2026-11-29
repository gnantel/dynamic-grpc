package com.gerardnantel.grpc.test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import com.gerardnantel.grpc.test.generated.TestEnum;
import com.gerardnantel.grpc.test.generated.TestMessage;
import com.gerardnantel.v1.Foov1;
import com.google.protobuf.Any;
import com.google.protobuf.ByteString;
import org.junit.Test;

/** Verifies scalar field mapping through the Spring gRPC server. */
public class ScalarFieldIntegrationTest extends SpringGrpcIntegrationTest {
    @Test
    public void parsesAndSerializesInt32Field() {
        int value = RandomValueGenerator.randomInt();
        TestMessage response = testUnary(newBuilder().setInt32Field(value));
        assertEquals(value, response.getInt32Field());
    }

    @Test
    public void parsesAndSerializesSignedInt32Field() {
        int value = RandomValueGenerator.randomSignedInt();
        TestMessage response = testUnary(newBuilder().setSignedInt32Field(value));
        assertEquals(value, response.getSignedInt32Field());
    }

    @Test
    public void parsesAndSerializesUnsignedInt32Field() {
        int value = RandomValueGenerator.randomUnsignedInt();
        TestMessage response = testUnary(newBuilder().setUnsignedInt32Field(value));
        assertEquals(value, response.getUnsignedInt32Field());
    }

    @Test
    public void parsesAndSerializesInt64Field() {
        long value = RandomValueGenerator.randomLong();
        TestMessage response = testUnary(newBuilder().setInt64Field(value));
        assertEquals(value, response.getInt64Field());
    }

    @Test
    public void parsesAndSerializesSignedInt64Field() {
        long value = RandomValueGenerator.randomSignedLong();
        TestMessage response = testUnary(newBuilder().setSignedInt64Field(value));
        assertEquals(value, response.getSignedInt64Field());
    }

    @Test
    public void parsesAndSerializesUnsignedInt64Field() {
        long value = RandomValueGenerator.randomUnsignedLong();
        TestMessage response = testUnary(newBuilder().setUnsignedInt64Field(value));
        assertEquals(value, response.getUnsignedInt64Field());
    }

    @Test
    public void parsesAndSerializesBoolField() {
        boolean value = RandomValueGenerator.randomBoolean();
        TestMessage response = testUnary(newBuilder().setBoolField(value));
        assertEquals(value, response.getBoolField());
    }

    @Test
    public void parsesAndSerializesEnumField() {
        TestEnum value = RandomValueGenerator.randomEnum(TestEnum.class);
        TestMessage response = testUnary(newBuilder().setEnumField(value));
        assertEquals(value, response.getEnumField());
    }

    @Test
    public void parsesAndSerializesFixed64Field() {
        long value = RandomValueGenerator.randomLong();
        TestMessage response = testUnary(newBuilder().setFixed64Field(value));
        assertEquals(value, response.getFixed64Field());
    }

    @Test
    public void parsesAndSerializesSignedFixed64Field() {
        long value = RandomValueGenerator.randomSignedLong();
        TestMessage response = testUnary(newBuilder().setSignedFixed64Field(value));
        assertEquals(value, response.getSignedFixed64Field());
    }

    @Test
    public void parsesAndSerializesDoubleField() {
        double value = RandomValueGenerator.randomDouble();
        TestMessage response = testUnary(newBuilder().setDoubleField(value));
        assertEquals(value, response.getDoubleField(), 0.0);
    }

    @Test
    public void parsesAndSerializesStringField() {
        String value = RandomValueGenerator.randomString();
        TestMessage response = testUnary(newBuilder().setStringField(value));
        assertEquals(value, response.getStringField());
    }

    @Test
    public void parsesAndSerializesBytesField() {
        byte[] value = RandomValueGenerator.randomBytes();
        TestMessage response = testUnary(newBuilder().setBytesField(ByteString.copyFrom(value)));
        assertArrayEquals(
                value,
                response.getBytesField()
                        .toByteArray()
        );
    }

    @Test
    public void parsesAndSerializesFixed32Field() {
        int value = RandomValueGenerator.randomInt();
        TestMessage response = testUnary(newBuilder().setFixed32Field(value));
        assertEquals(value, response.getFixed32Field());
    }

    @Test
    public void parsesAndSerializesSignedFixed32Field() {
        int value = RandomValueGenerator.randomSignedInt();
        TestMessage response = testUnary(newBuilder().setSignedFixed32Field(value));
        assertEquals(value, response.getSignedFixed32Field());
    }

    @Test
    public void parsesAndSerializesFloatField() {
        float value = RandomValueGenerator.randomFloat();
        TestMessage response = testUnary(newBuilder().setFloatField(value));
        assertEquals(value, response.getFloatField(), 0.0f);
    }

    @Test
    public void parsesAndSerializesAnyField() {
        Foov1.Foo foo = Foov1.Foo.newBuilder()
                .setIntField(RandomValueGenerator.randomInt())
                .setStringField(RandomValueGenerator.randomString())
                .build();
        Any any = Any.newBuilder()
                .setTypeUrl("type.googleapis.com/com.gerardnantel.v1.Foo")
                .setValue(foo.toByteString())
                .build();
        TestMessage response = testUnary(newBuilder().setAnyField(any));
        assertEquals(any, response.getAnyField());
    }
}
