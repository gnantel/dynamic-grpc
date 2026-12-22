package com.gerardnantel.grpc.field.serializer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import org.junit.Test;

/**
 * Verifies repeated field values traverse lists and arrays through shape-specific adapters.
 */
public class RepeatedFieldValueReaderTest {
    @Test
    public void usesLinkedListIteratorWithoutIndexedAccess() throws Exception {
        assertValues("linkedValues", List.of(4, 5, 6), CollectionRepeatedFieldValues.class);
    }

    @Test
    public void usesArrayListIteratorWithoutIndexedAccess() throws Exception {
        assertValues("arrayListValues", List.of(7, 8, 9), CollectionRepeatedFieldValues.class);
    }

    @Test
    public void usesSetIterationOrder() throws Exception {
        assertValues("setValues", List.of(9, 7, 8), CollectionRepeatedFieldValues.class);
    }

    @Test
    public void usesReflectionIteratorForPrimitiveArray() throws Exception {
        assertValues("arrayValues", List.of(10, 11, 12), ArrayRepeatedFieldValues.class);
    }

    private static void assertValues(String fieldName, List<Integer> expected, Class<?> adapterType) throws Exception {
        RepeatedFieldValues<Integer> values = readValues(fieldName);

        assertTrue(adapterType.isInstance(values));
        assertFalse(values.isEmpty());
        assertEquals(expected.size(), values.size());
        List<Integer> traversedValues = new ArrayList<>();
        values.forEach(traversedValues::add);
        assertEquals(expected, traversedValues);
    }

    private static RepeatedFieldValues<Integer> readValues(String fieldName) throws Exception {
        Field field = TestMessage.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return new RepeatedFieldValueReader<>(field, Integer.class).read(new TestMessage());
    }

    @SuppressWarnings("UnusedVariable")
    private static final class TestMessage {
        private final List<Integer> linkedValues = new RejectingLinkedList<>(List.of(4, 5, 6));
        private final List<Integer> arrayListValues = new RejectingArrayList<>(List.of(7, 8, 9));
        private final Set<Integer> setValues = new LinkedHashSet<>(List.of(9, 7, 8));
        private final int[] arrayValues = {10, 11, 12};
    }

    @SuppressWarnings("JdkObsolete")
    private static final class RejectingLinkedList<ElementType> extends LinkedList<ElementType> {
        private static final long serialVersionUID = 1L;

        private RejectingLinkedList(List<ElementType> values) {
            addAll(values);
        }

        @Override
        public ElementType get(int index) {
            throw new AssertionError("LinkedList indexed access must not be used");
        }
    }

    private static final class RejectingArrayList<ElementType> extends ArrayList<ElementType> {
        private static final long serialVersionUID = 1L;

        private RejectingArrayList(List<ElementType> values) {
            addAll(values);
        }

        @Override
        public ElementType get(int index) {
            throw new AssertionError("ArrayList indexed access must not be used");
        }
    }
}
