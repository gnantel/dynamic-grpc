package com.gerardnantel.grpc.field.serializer;

/**
 * Provides repeatable traversal and size information for one repeated Java field value.
 */
interface RepeatedFieldValues<ElementType> extends Iterable<ElementType> {
    boolean isEmpty();

    int size();
}
