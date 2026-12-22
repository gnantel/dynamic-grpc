package com.gerardnantel.grpc.field.parser;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Accumulates repeated field elements until message parsing finishes.
 *
 * Array lengths are known only after every packed and unpacked occurrence is parsed, so arrays are assigned once at message completion.
 */
final class RepeatedFieldParsingContext {
    private final Map<Field, ArrayAccumulator> arrayAccumulatorsByField = new LinkedHashMap<>();

    void appendArrayElement(Field field, Object message, Class<?> componentType, Object value) {
        arrayAccumulatorsByField
                .computeIfAbsent(field, ignored -> new ArrayAccumulator(field, message, componentType))
                .add(value);
    }

    void finish() {
        arrayAccumulatorsByField.values().forEach(ArrayAccumulator::assignToMessage);
    }

    private static final class ArrayAccumulator {
        private final Field field;
        private final Object message;
        private final Class<?> componentType;
        private final List<Object> values = new ArrayList<>();

        private ArrayAccumulator(Field field, Object message, Class<?> componentType) {
            this.field = field;
            this.message = message;
            this.componentType = componentType;
            addExistingValues();
        }

        private void addExistingValues() {
            try {
                Object existingArray = field.get(message);
                if (existingArray == null) {
                    return;
                }
                for (int index = 0; index < Array.getLength(existingArray); index++) {
                    values.add(Array.get(existingArray, index));
                }
            } catch (IllegalAccessException exception) {
                throw new IllegalStateException(exception);
            }
        }

        private void add(Object value) {
            values.add(value);
        }

        private void assignToMessage() {
            Object array = Array.newInstance(componentType, values.size());
            for (int index = 0; index < values.size(); index++) {
                Array.set(array, index, values.get(index));
            }
            try {
                field.set(message, array);
            } catch (IllegalAccessException exception) {
                throw new IllegalStateException(exception);
            }
        }
    }
}
