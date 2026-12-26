package com.gerardnantel.grpc.field;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.Set;

/** Matches repeated-field assignment checks to the mutable storage used for decoded elements. */
public enum CollectionStorage {
    ARRAY_LIST(ArrayList.class),
    LINKED_LIST(LinkedList.class),
    ORDERED_SET(LinkedHashSet.class);

    private final Class<?> implementation;

    CollectionStorage(Class<?> implementation) {
        this.implementation = implementation;
    }

    public static CollectionStorage forType(Class<?> type) {
        if (Set.class.isAssignableFrom(type)) {
            return ORDERED_SET;
        }
        return type == LinkedList.class ? LINKED_LIST : ARRAY_LIST;
    }

    Class<?> implementation() {
        return implementation;
    }

    @SuppressWarnings("JdkObsolete")
    public <E> Collection<E> create() {
        return switch (this) {
            case ARRAY_LIST -> new ArrayList<>();
            case LINKED_LIST -> new LinkedList<>();
            case ORDERED_SET -> new LinkedHashSet<>();
        };
    }
}
