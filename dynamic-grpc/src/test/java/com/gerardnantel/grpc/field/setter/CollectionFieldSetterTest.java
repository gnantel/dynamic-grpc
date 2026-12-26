package com.gerardnantel.grpc.field.setter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.google.common.reflect.TypeToken;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.junit.Test;

/**
 * Verifies that appending decoded elements preserves initializer values and set iteration order.
 */
public class CollectionFieldSetterTest {
    @Test
    public void preservesExistingListImplementationAndValues() throws Exception {
        TestMessage message = new TestMessage();
        List<String> originalValues = message.values;

        setter("values").set(message, "parsed");

        assertSame(originalValues, message.values);
        assertEquals(List.of("initial", "parsed"), message.values);
    }

    @Test
    public void reusesOneSetterAcrossMutableAndImmutableInitializersInBothOrders() throws Exception {
        var setter = setter("alternatingValues");
        var first = new TestMessage();
        var second = new TestMessage();
        var third = new TestMessage();
        List<String> firstList = new ArrayList<>(List.of("first"));
        List<String> secondList = List.of("second");
        List<String> thirdList = new ArrayList<>(List.of("third"));
        first.alternatingValues = firstList;
        second.alternatingValues = secondList;
        third.alternatingValues = thirdList;

        setter.set(first, "a");
        setter.set(second, "b");
        List<String> replacement = second.alternatingValues;
        setter.set(third, "c");
        setter.set(second, "d");

        assertSame(firstList, first.alternatingValues);
        assertEquals(List.of("first", "a"), firstList);
        assertNotSame(secondList, replacement);
        assertSame(replacement, second.alternatingValues);
        assertEquals(List.of("second", "b", "d"), replacement);
        assertSame(thirdList, third.alternatingValues);
        assertEquals(List.of("third", "c"), thirdList);
    }

    @Test
    public void preservesExistingLinkedHashSetIdentity() throws Exception {
        TestMessage message = new TestMessage();
        Set<String> originalValues = message.linkedValues;

        setter("linkedValues").set(message, "parsed");

        assertSame(originalValues, message.linkedValues);
        assertEquals(List.of("initial", "parsed"), List.copyOf(message.linkedValues));
    }

    @Test
    public void normalizesHashSetInIterationOrder() throws Exception {
        TestMessage message = new TestMessage();
        Set<String> originalValues = message.hashValues;
        List<String> expectedValues = new ArrayList<>(originalValues);
        expectedValues.add("parsed");

        setter("hashValues").set(message, "parsed");

        assertNotSame(originalValues, message.hashValues);
        assertTrue(message.hashValues instanceof LinkedHashSet);
        assertEquals(expectedValues, List.copyOf(message.hashValues));
        assertTrue(message.hashValues.add("mutable"));
    }

    @Test
    public void normalizesImmutableSet() throws Exception {
        TestMessage message = new TestMessage();
        Set<String> originalValues = message.immutableValues;
        List<String> expectedValues = new ArrayList<>(originalValues);
        expectedValues.add("parsed");

        setter("immutableValues").set(message, "parsed");

        assertNotSame(originalValues, message.immutableValues);
        assertTrue(message.immutableValues instanceof LinkedHashSet);
        assertEquals(expectedValues, List.copyOf(message.immutableValues));
        assertTrue(message.immutableValues.add("mutable"));
    }

    private static IFieldSetter<String> setter(String fieldName) throws Exception {
        Field field = TestMessage.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return new FieldSetterFactory().create(field, TypeToken.of(field.getGenericType()));
    }

    private static final class TestMessage {
        private List<String> alternatingValues;
        private final List<String> values = new ExistingList();
        private Set<String> linkedValues = new LinkedHashSet<>(List.of("initial"));
        private Set<String> hashValues = new HashSet<>(List.of("first", "second"));
        private Set<String> immutableValues = Set.of("first", "second");
    }

    private static final class ExistingList extends ArrayList<String> {
        private static final long serialVersionUID = 1L;

        private ExistingList() {
            add("initial");
        }
    }
}
