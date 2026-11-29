package com.gerardnantel.grpc.field.serializer;

import static org.junit.Assert.assertEquals;

import java.lang.reflect.Field;
import org.junit.Test;

/**
 * Verifies raw-type validation for reflected field values.
 */
public class FieldValueReaderTest {
    @Test
    public void readsValueWhenExpectedTypeMatches() throws Exception {
        Field field = accessibleField("text");
        FieldValueReader<String> reader = new FieldValueReader<>(field, String.class);

        assertEquals("value", reader.read(new TestMessage()));
    }

    @Test
    public void readsBoxedValueFromPrimitiveField() throws Exception {
        Field field = accessibleField("number");
        FieldValueReader<Integer> reader = new FieldValueReader<>(field, int.class);

        assertEquals(Integer.valueOf(42), reader.read(new TestMessage()));
    }

    @Test(expected = ClassCastException.class)
    public void rejectsValueWhenExpectedRawTypeDiffers() throws Exception {
        Field field = accessibleField("text");
        FieldValueReader<Integer> reader = new FieldValueReader<>(field, Integer.class);

        reader.read(new TestMessage());
    }

    private static Field accessibleField(String name) throws Exception {
        Field field = TestMessage.class.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    @SuppressWarnings("UnusedVariable")
    private static final class TestMessage {
        private final String text = "value";
        private final int number = 42;
    }
}
