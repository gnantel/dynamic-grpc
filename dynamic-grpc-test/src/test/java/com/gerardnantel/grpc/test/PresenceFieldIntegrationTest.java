package com.gerardnantel.grpc.test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import com.gerardnantel.grpc.test.generated.TestEnum;
import com.gerardnantel.grpc.test.generated.TestMessage;
import com.gerardnantel.v2.Foov2;
import com.google.protobuf.Any;
import com.google.protobuf.ByteString;
import org.junit.Test;

/** Verifies optional and oneof field mapping through the Spring gRPC server. */
public class PresenceFieldIntegrationTest extends SpringGrpcIntegrationTest {

    @Test
    public void shouldParseAndSerializeOptionalField() {
        int value = RandomValueGenerator.randomInt();
        TestMessage response = testUnary(newBuilder().setOptionalInt32Field(value));
        assertEquals(TestMessage.OptionalIntCase.OPTIONALINT32FIELD, response.getOptionalIntCase());
        assertEquals(value, response.getOptionalInt32Field());
    }

    @Test
    public void shouldIgnoreMissingOptionalField() {
        TestMessage response = testUnary();
        assertEquals(TestMessage.OptionalIntCase.OPTIONALINT_NOT_SET, response.getOptionalIntCase());
    }

    @Test
    public void shouldParseAndSerializeInt32OneOf() {
        int value = RandomValueGenerator.randomInt();
        TestMessage response = testUnary(newBuilder().setInt32OneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.INT32ONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getInt32OneOf());
    }

    @Test
    public void shouldParseAndSerializeSignedInt32OneOf() {
        int value = RandomValueGenerator.randomSignedInt();
        TestMessage response = testUnary(newBuilder().setSignedInt32OneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.SIGNEDINT32ONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getSignedInt32OneOf());
    }

    @Test
    public void shouldParseAndSerializeUnsignedInt32OneOf() {
        int value = RandomValueGenerator.randomUnsignedInt();
        TestMessage response = testUnary(newBuilder().setUnsignedInt32OneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.UNSIGNEDINT32ONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getUnsignedInt32OneOf());
    }

    @Test
    public void shouldParseAndSerializeInt64OneOf() {
        long value = RandomValueGenerator.randomLong();
        TestMessage response = testUnary(newBuilder().setInt64OneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.INT64ONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getInt64OneOf());
    }

    @Test
    public void shouldParseAndSerializeSignedInt64OneOf() {
        long value = RandomValueGenerator.randomSignedLong();
        TestMessage response = testUnary(newBuilder().setSignedInt64OneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.SIGNEDINT64ONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getSignedInt64OneOf());
    }

    @Test
    public void shouldParseAndSerializeUnsignedInt64OneOf() {
        long value = RandomValueGenerator.randomUnsignedLong();
        TestMessage response = testUnary(newBuilder().setUnsignedInt64OneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.UNSIGNEDINT64ONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getUnsignedInt64OneOf());
    }

    @Test
    public void shouldParseAndSerializeBoolOneOf() {
        boolean value = RandomValueGenerator.randomBoolean();
        TestMessage response = testUnary(newBuilder().setBoolOneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.BOOLONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getBoolOneOf());
    }

    @Test
    public void shouldParseAndSerializeEnumOneOf() {
        TestEnum value = RandomValueGenerator.randomEnum(TestEnum.class);
        TestMessage response = testUnary(newBuilder().setEnumOneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.ENUMONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getEnumOneOf());
    }

    @Test
    public void shouldParseAndSerializeFixed64OneOf() {
        long value = RandomValueGenerator.randomLong();
        TestMessage response = testUnary(newBuilder().setFixed64OneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.FIXED64ONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getFixed64OneOf());
    }

    @Test
    public void shouldParseAndSerializeSignedFixed64OneOf() {
        long value = RandomValueGenerator.randomSignedLong();
        TestMessage response = testUnary(newBuilder().setSignedFixed64OneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.SIGNEDFIXED64ONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getSignedFixed64OneOf());
    }

    @Test
    public void shouldParseAndSerializeDoubleOneOf() {
        double value = RandomValueGenerator.randomDouble();
        TestMessage response = testUnary(newBuilder().setDoubleOneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.DOUBLEONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getDoubleOneOf(), 0.0);
    }

    @Test
    public void shouldParseAndSerializeStringOneOf() {
        String value = RandomValueGenerator.randomString();
        TestMessage response = testUnary(newBuilder().setStringOneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.STRINGONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getStringOneOf());
    }

    @Test
    public void shouldParseAndSerializeBytesOneOf() {
        byte[] value = RandomValueGenerator.randomBytes();
        TestMessage response = testUnary(newBuilder().setBytesOneOf(ByteString.copyFrom(value)));
        assertEquals(TestMessage.AllFieldsUnionCase.BYTESONEOF, response.getAllFieldsUnionCase());
        assertArrayEquals(value, response.getBytesOneOf().toByteArray());
    }

    @Test
    public void shouldParseAndSerializeFixed32OneOf() {
        int value = RandomValueGenerator.randomInt();
        TestMessage response = testUnary(newBuilder().setFixed32OneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.FIXED32ONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getFixed32OneOf());
    }

    @Test
    public void shouldParseAndSerializeSignedFixed32OneOf() {
        int value = RandomValueGenerator.randomSignedInt();
        TestMessage response = testUnary(newBuilder().setSignedFixed32OneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.SIGNEDFIXED32ONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getSignedFixed32OneOf());
    }

    @Test
    public void shouldParseAndSerializeFloatOneOf() {
        float value = RandomValueGenerator.randomFloat();
        TestMessage response = testUnary(newBuilder().setFloatOneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.FLOATONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getFloatOneOf(), 0.0f);
    }

    @Test
    public void shouldParseAndSerializeAnyOneOf() {
        Foov2.Foo foo = Foov2.Foo.newBuilder()
                .setIntField(RandomValueGenerator.randomInt())
                .setStringField(RandomValueGenerator.randomString())
                .build();
        Any any = Any.newBuilder()
                .setTypeUrl("type.googleapis.com/com.gerardnantel.v2.Foo")
                .setValue(foo.toByteString())
                .build();
        TestMessage response = testUnary(newBuilder().setAnyOneOf(any));
        assertEquals(TestMessage.AllFieldsUnionCase.ANYONEOF, response.getAllFieldsUnionCase());
        assertEquals(any, response.getAnyOneOf());
    }
}
