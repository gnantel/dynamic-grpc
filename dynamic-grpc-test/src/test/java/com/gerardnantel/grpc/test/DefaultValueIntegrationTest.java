package com.gerardnantel.grpc.test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;

import com.gerardnantel.grpc.test.generated.TestEnum;
import com.gerardnantel.grpc.test.generated.TestMessage;
import com.google.protobuf.Any;
import java.util.Collections;
import org.junit.Test;

/** Verifies protobuf default values through the Spring gRPC server. */
public class DefaultValueIntegrationTest extends SpringGrpcIntegrationTest {
    @Test
    public void defaultsIntegerFieldsToZero() {
        TestMessage response = testUnary();

        assertEquals(0, response.getInt32Field());
        assertEquals(0, response.getSignedInt32Field());
        assertEquals(0, response.getUnsignedInt32Field());
        assertEquals(0, response.getFixed32Field());
        assertEquals(0, response.getSignedFixed32Field());

        assertEquals(0, response.getOptionalInt32Field());
        assertEquals(0, response.getInt32OneOf());
        assertEquals(0, response.getUnsignedInt32OneOf());
        assertEquals(0, response.getSignedInt32OneOf());
        assertEquals(0, response.getFixed32OneOf());
        assertEquals(0, response.getSignedFixed32OneOf());
    }

    @Test
    public void defaultsLongFieldsToZero() {
        TestMessage response = testUnary();

        assertEquals(0L, response.getInt64Field());
        assertEquals(0L, response.getSignedInt64Field());
        assertEquals(0L, response.getUnsignedInt64Field());
        assertEquals(0L, response.getFixed64Field());
        assertEquals(0L, response.getSignedFixed64Field());

        assertEquals(0L, response.getInt64OneOf());
        assertEquals(0L, response.getSignedInt64OneOf());
        assertEquals(0L, response.getUnsignedInt64OneOf());
        assertEquals(0L, response.getFixed64OneOf());
        assertEquals(0L, response.getSignedFixed64OneOf());
    }

    @Test
    public void defaultsRealNumberFieldsToZero() {
        TestMessage response = testUnary();
        assertEquals(0.0f, response.getFloatField(), 0.0f);
        assertEquals(0.0, response.getDoubleField(), 0.0);
        assertEquals(0.0f, response.getFloatOneOf(), 0.0f);
        assertEquals(0.0, response.getDoubleOneOf(), 0.0);
    }

    @Test
    public void defaultsBooleanFieldsToFalse() {
        TestMessage response = testUnary();
        assertFalse(response.getBoolField());
        assertFalse(response.getBoolOneOf());
    }

    @Test
    public void defaultsEnumFieldsToFirstValue() {
        TestMessage response = testUnary();
        assertEquals(TestEnum.FIRST_VALUE, response.getEnumField());
        assertEquals(TestEnum.FIRST_VALUE, response.getEnumOneOf());
    }

    @Test
    public void defaultsStringFieldsToEmpty() {
        TestMessage response = testUnary();
        assertEquals("", response.getStringField());
        assertEquals("", response.getStringOneOf());
    }

    @Test
    public void defaultsByteArrayFieldsToEmpty() {
        TestMessage response = testUnary();
        assertArrayEquals(
                new byte[]{},
                response.getBytesField()
                        .toByteArray()
        );
        assertArrayEquals(
                new byte[]{},
                response.getBytesOneOf()
                        .toByteArray()
        );
    }

    @Test
    public void defaultsAnyFieldsToDefaultInstance() {
        TestMessage response = testUnary();
        assertSame(Any.getDefaultInstance(), response.getAnyField());
        assertSame(Any.getDefaultInstance(), response.getAnyOneOf());
    }

    @Test
    public void defaultsListFieldsToEmpty() {
        TestMessage response = testUnary();
        assertEquals(Collections.emptyList(), response.getInt32ListList());
        assertEquals(Collections.emptyList(), response.getSignedInt32ListList());
        assertEquals(Collections.emptyList(), response.getUnsignedInt32ListList());
        assertEquals(Collections.emptyList(), response.getInt64ListList());
        assertEquals(Collections.emptyList(), response.getSignedInt64ListList());
        assertEquals(Collections.emptyList(), response.getUnsignedInt64ListList());
        assertEquals(Collections.emptyList(), response.getBoolListList());
        assertEquals(Collections.emptyList(), response.getEnumListList());
        assertEquals(Collections.emptyList(), response.getFixed64ListList());
        assertEquals(Collections.emptyList(), response.getSignedFixed64ListList());
        assertEquals(Collections.emptyList(), response.getDoubleListList());
        assertEquals(Collections.emptyList(), response.getStringListList());
        assertEquals(Collections.emptyList(), response.getBytesListList());
        assertEquals(Collections.emptyList(), response.getFixed32ListList());
        assertEquals(Collections.emptyList(), response.getSignedFixed32ListList());
        assertEquals(Collections.emptyList(), response.getFloatListList());
    }

    @Test
    @SuppressWarnings("AssertEqualsBetweenInconvertibleTypes")
    public void defaultsMapFieldsToEmpty() {
        TestMessage response = testUnary();

        assertEquals(Collections.emptyMap(), response.getInt32ByInt32Map());
        assertEquals(Collections.emptyMap(), response.getInt32ByUnsignedInt32Map());
        assertEquals(Collections.emptyMap(), response.getInt32BySignedInt32Map());
        assertEquals(Collections.emptyMap(), response.getInt32ByInt64Map());
        assertEquals(Collections.emptyMap(), response.getInt32ByUnsignedInt64Map());
        assertEquals(Collections.emptyMap(), response.getInt32BySignedInt64Map());
        assertEquals(Collections.emptyMap(), response.getInt32ByBoolMap());
        assertEquals(Collections.emptyMap(), response.getInt32ByFixed64Map());
        assertEquals(Collections.emptyMap(), response.getInt32BySignedFixed64Map());
        assertEquals(Collections.emptyMap(), response.getInt32ByStringMap());
        assertEquals(Collections.emptyMap(), response.getInt32ByFixed32Map());
        assertEquals(Collections.emptyMap(), response.getInt32BySignedFixed32Map());

        assertEquals(Collections.emptyMap(), response.getUnsignedInt32ByInt32Map());
        assertEquals(Collections.emptyMap(), response.getSignedInt32ByInt32Map());
        assertEquals(Collections.emptyMap(), response.getInt64ByInt32Map());
        assertEquals(Collections.emptyMap(), response.getUnsignedInt64ByInt32Map());
        assertEquals(Collections.emptyMap(), response.getSignedInt64ByInt32Map());
        assertEquals(Collections.emptyMap(), response.getBoolsByInt32Map());
        assertEquals(Collections.emptyMap(), response.getEnumsByInt32Map());
        assertEquals(Collections.emptyMap(), response.getFixed64ByInt32Map());
        assertEquals(Collections.emptyMap(), response.getSignedFixed64ByInt32Map());
        assertEquals(Collections.emptyMap(), response.getDoublesByInt32Map());
        assertEquals(Collections.emptyMap(), response.getStringsByInt32Map());
        assertEquals(Collections.emptyMap(), response.getBytesByInt32Map());
        assertEquals(Collections.emptyMap(), response.getFixed32ByInt32Map());
        assertEquals(Collections.emptyMap(), response.getSignedFixed32ByInt32Map());
        assertEquals(Collections.emptyMap(), response.getFloatsByInt32Map());
        assertEquals(Collections.emptyMap(), response.getMessagesByInt32Map());
    }
}
