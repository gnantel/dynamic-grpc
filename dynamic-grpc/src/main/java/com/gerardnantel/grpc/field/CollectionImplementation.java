package com.gerardnantel.grpc.field;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.Set;

/** Matches repeated-field assignment checks to the mutable storage used for decoded elements. */
public enum CollectionImplementation {
    ARRAY_LIST(ArrayList.class),
    LINKED_LIST(LinkedList.class),
    LINKED_HASH_SET(LinkedHashSet.class);

    private final Class<?> implementationClass;

    CollectionImplementation(Class<?> implementationClass) {
        this.implementationClass = implementationClass;
    }

    public static CollectionImplementation forFieldType(Class<?> fieldType) {
        if (Set.class.isAssignableFrom(fieldType)) {
            return LINKED_HASH_SET;
        }
        return fieldType == LinkedList.class ? LINKED_LIST : ARRAY_LIST;
    }

    Class<?> implementationClass() {
        return implementationClass;
    }

    @SuppressWarnings("JdkObsolete")
    public <E> Collection<E> createCollection() {
        return switch (this) {
            case ARRAY_LIST -> new ArrayList<>();
            case LINKED_LIST -> new LinkedList<>();
            case LINKED_HASH_SET -> new LinkedHashSet<>();
        };
    }
}
