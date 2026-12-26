package com.gerardnantel.grpc.field.setter;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Retains mutable lists and LinkedHashSet instances. Other sets need a copy to preserve insertion order as elements arrive.
 */
final class CollectionFieldSetter<ElementType> extends ContainerFieldSetter<Collection<ElementType>, ElementType> {
    private final boolean setField;

    CollectionFieldSetter(Field field) {
        super(field);
        setField = Set.class.isAssignableFrom(field.getType());
    }

    @Override
    Collection<ElementType> storageFor(Collection<ElementType> original) {
        if (original == null) {
            return setField ? new LinkedHashSet<>() : new ArrayList<>();
        }
        if (setField && !(original instanceof LinkedHashSet<?>)) {
            return mutableCopy(original);
        }
        return original;
    }

    @Override
    void add(Collection<ElementType> target, ElementType element) {
        target.add(element);
    }

    @Override
    Collection<ElementType> mutableCopy(Collection<ElementType> original) {
        return setField ? new LinkedHashSet<>(original) : new ArrayList<>(original);
    }
}
