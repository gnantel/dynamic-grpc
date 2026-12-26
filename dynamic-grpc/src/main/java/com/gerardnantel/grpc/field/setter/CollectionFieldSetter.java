package com.gerardnantel.grpc.field.setter;

import com.gerardnantel.grpc.field.CollectionImplementation;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.LinkedHashSet;

/**
 * Retains mutable lists and LinkedHashSet instances. Other sets need a copy to preserve insertion order as elements arrive.
 */
final class CollectionFieldSetter<ElementType> extends ContainerFieldSetter<Collection<ElementType>, ElementType> {
    private final CollectionImplementation implementation;

    CollectionFieldSetter(Field field, CollectionImplementation implementation) {
        super(field);
        this.implementation = implementation;
    }

    @Override
    Collection<ElementType> storageFor(Collection<ElementType> original) {
        if (original == null) {
            return implementation.createCollection();
        }
        if (implementation == CollectionImplementation.LINKED_HASH_SET && !(original instanceof LinkedHashSet<?>)) {
            return mutableCopy(original);
        }
        return original;
    }

    @Override
    Collection<ElementType> mutableCopy(Collection<ElementType> original) {
        Collection<ElementType> copy = implementation.createCollection();
        copy.addAll(original);
        return copy;
    }

    @Override
    void add(Collection<ElementType> target, ElementType element) {
        target.add(element);
    }
}
