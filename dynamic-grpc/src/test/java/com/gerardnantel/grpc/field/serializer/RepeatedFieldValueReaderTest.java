package com.gerardnantel.grpc.field.serializer;

import static org.junit.Assert.assertEquals;

import com.gerardnantel.grpc.field.serializer.RepeatedFieldValueReader.IndexedRepeatedValues;
import java.lang.reflect.Field;
import java.util.LinkedList;
import java.util.List;
import org.junit.Test;

/**
 * Verifies repeated field values provide efficient indexed traversal for lists and arrays.
 */
public class RepeatedFieldValueReaderTest {
    @Test
    public void copiesLinkedListBeforeIndexedTraversal() throws Exception {
        Field field = TestMessage.class.getDeclaredField("values");
        field.setAccessible(true);
        RepeatedFieldValueReader<Integer> reader = new RepeatedFieldValueReader<>(field, Integer.class);

        IndexedRepeatedValues<Integer> values = reader.read(new TestMessage());

        assertEquals(3, values.size());
        assertEquals(Integer.valueOf(4), values.get(0));
        assertEquals(Integer.valueOf(5), values.get(1));
        assertEquals(Integer.valueOf(6), values.get(2));
    }

    @SuppressWarnings("UnusedVariable")
    private static final class TestMessage {
        private final List<Integer> values = new RejectingIndexedAccessList<>(List.of(4, 5, 6));
    }

    @SuppressWarnings("JdkObsolete")
    private static final class RejectingIndexedAccessList<ElementType> extends LinkedList<ElementType> {
        private static final long serialVersionUID = 1L;

        private RejectingIndexedAccessList(List<ElementType> values) {
            addAll(values);
        }

        @Override
        public ElementType get(int index) {
            throw new AssertionError("LinkedList indexed access must not be used");
        }
    }
}
