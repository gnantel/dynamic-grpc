package com.gerardnantel.grpc.utils;

import java.util.Collection;
import java.util.function.Function;

/**
 * Chooses an array-backed or map-backed integer-keyed collection.
 */
public class IntegerKeyedCollectionFactory {
    public static <ElementType, KeyContainerType> IIntegerKeyedCollection<ElementType> create(
            Collection<KeyContainerType> keyContainers,
            Function<KeyContainerType, Integer> keyExtractor
    ) {
        int maxKey = 0;
        int numElements = 0;
        for (KeyContainerType keyContainer : keyContainers) {
            int key = keyExtractor.apply(keyContainer);
            if (key > maxKey) {
                maxKey = key;
            }
            ++numElements;
        }

        // TODO: Figure out the proper heuristic to determine when to use an array vs. a map
        if ((maxKey
                - numElements) < numElements) {
            return new ArrayBackedIntegerKeyedCollection<>(
                    maxKey
                            + 1
            );
        }
        return new MapBackedIntegerKeyedCollection<>(numElements);
    }
}
