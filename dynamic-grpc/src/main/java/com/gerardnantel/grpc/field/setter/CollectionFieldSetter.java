package com.gerardnantel.grpc.field.setter;

import com.gerardnantel.grpc.field.CollectionStorage;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.LinkedHashSet;

/**
 * Retains mutable lists and LinkedHashSet instances. Other sets need a copy to preserve insertion order as elements arrive.
 */
final class CollectionFieldSetter<ElementType> extends ContainerFieldSetter<Collection<ElementType>, ElementType> {
    private final CollectionStorage storage;

    CollectionFieldSetter(Field field, CollectionStorage storage) {
        super(field);
        this.storage = storage;
    }

    @Override
    Collection<ElementType> storageFor(Collection<ElementType> original) {
        if (original == null) {
            return storage.create();
        }
        if (storage == CollectionStorage.ORDERED_SET && !(original instanceof LinkedHashSet<?>)) {
            return mutableCopy(original);
        }
        return original;
    }

    @Override
    Collection<ElementType> mutableCopy(Collection<ElementType> original) {
        Collection<ElementType> copy = storage.create();
        copy.addAll(original);
        return copy;
    }

    @Override
    void add(Collection<ElementType> target, ElementType element) {
        target.add(element);
    }
}
