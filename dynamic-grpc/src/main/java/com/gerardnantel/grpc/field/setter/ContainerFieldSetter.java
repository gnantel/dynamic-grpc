package com.gerardnantel.grpc.field.setter;

import java.lang.reflect.Field;

/**
 * Adds decoded values to a message's own container. Mutability can differ between instances of the same field, so a rejected mutation
 * replaces only that instance's initializer. Later values use the replacement directly.
 */
abstract class ContainerFieldSetter<Container, Element> implements IFieldSetter<Element> {
    private final DecodedFieldAccessor field;

    ContainerFieldSetter(Field field) {
        this.field = new DecodedFieldAccessor(field);
    }

    @Override
    @SuppressWarnings("unchecked")
    public final <Message> void set(Message message, Element element) {
        try {
            Container original = (Container) field.read(message);
            Container updated = addToContainer(original, element);
            if (updated != original) {
                field.write(message, updated);
            }
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private Container addToContainer(Container original, Element element) {
        Container target = storageFor(original);
        try {
            add(target, element);
            return target;
        } catch (UnsupportedOperationException immutable) {
            Container copy = mutableCopy(target);
            add(copy, element);
            return copy;
        }
    }

    abstract Container storageFor(Container original);

    abstract void add(Container target, Element element);

    abstract Container mutableCopy(Container original);
}
