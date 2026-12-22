package com.gerardnantel.grpc.field.setter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.gerardnantel.grpc.field.RepeatedCollectionStorage;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.junit.Test;

/**
 * Verifies collection setters preserve or normalize existing storage according to repeated-field policy.
 */
public class CollectionFieldSetterTest {
    @Test
    public void preservesExistingListImplementationAndValues() throws Exception {
        TestMessage message = new TestMessage();
        List<String> originalValues = message.values;

        setter("values", RepeatedCollectionStorage.LIST).set(message, "parsed");

        assertSame(originalValues, message.values);
        assertEquals(List.of("initial", "parsed"), message.values);
    }

    @Test
    public void preservesExistingLinkedHashSetIdentity() throws Exception {
        TestMessage message = new TestMessage();
        Set<String> originalValues = message.linkedValues;

        setter("linkedValues", RepeatedCollectionStorage.SET).set(message, "parsed");

        assertSame(originalValues, message.linkedValues);
        assertEquals(List.of("initial", "parsed"), List.copyOf(message.linkedValues));
    }

    @Test
    public void normalizesHashSetInIterationOrder() throws Exception {
        TestMessage message = new TestMessage();
        Set<String> originalValues = message.hashValues;
        List<String> expectedValues = new ArrayList<>(originalValues);
        expectedValues.add("parsed");

        setter("hashValues", RepeatedCollectionStorage.SET).set(message, "parsed");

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

        setter("immutableValues", RepeatedCollectionStorage.SET).set(message, "parsed");

        assertNotSame(originalValues, message.immutableValues);
        assertTrue(message.immutableValues instanceof LinkedHashSet);
        assertEquals(expectedValues, List.copyOf(message.immutableValues));
        assertTrue(message.immutableValues.add("mutable"));
    }

    @Test
    public void normalizesImmutableSetWhenFieldIsEncounteredWithoutValues() throws Exception {
        TestMessage message = new TestMessage();
        List<String> expectedValues = new ArrayList<>(message.immutableValues);

        setter("immutableValues", RepeatedCollectionStorage.SET).fieldEncountered(message);

        assertTrue(message.immutableValues instanceof LinkedHashSet);
        assertEquals(expectedValues, new ArrayList<>(message.immutableValues));
        assertTrue(message.immutableValues.add("mutable"));
    }

    @Test
    public void createsEmptySetWhenFieldIsEncounteredWithoutValues() throws Exception {
        TestMessage message = new TestMessage();

        setter("nullSetValues", RepeatedCollectionStorage.SET).fieldEncountered(message);

        assertTrue(message.nullSetValues instanceof LinkedHashSet);
        assertTrue(message.nullSetValues.isEmpty());
        assertTrue(message.nullSetValues.add("mutable"));
    }

    @Test
    public void leavesListStorageUnchangedWhenFieldIsEncounteredWithoutValues() throws Exception {
        TestMessage message = new TestMessage();

        setter("nullListValues", RepeatedCollectionStorage.LIST).fieldEncountered(message);

        assertNull(message.nullListValues);
    }

    private static CollectionFieldSetter<String> setter(String fieldName, RepeatedCollectionStorage storage)
            throws Exception {
        Field field = TestMessage.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return new CollectionFieldSetter<>(field, storage);
    }

    private static final class TestMessage {
        private final List<String> values = new ExistingList();
        private Set<String> linkedValues = new LinkedHashSet<>(List.of("initial"));
        private Set<String> hashValues = new HashSet<>(List.of("first", "second"));
        private Set<String> immutableValues = Set.of("first", "second");
        private Set<String> nullSetValues;
        private List<String> nullListValues;
    }

    private static final class ExistingList extends ArrayList<String> {
        private static final long serialVersionUID = 1L;

        private ExistingList() {
            add("initial");
        }
    }
}
