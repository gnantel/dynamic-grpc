package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMappingDefaults;
import com.gerardnantel.grpc.field.MapImplementation;
import com.google.common.reflect.TypeToken;
import java.util.Map;
import java.util.function.Consumer;

/** Checks whether a decoded map can be assigned to its resolved Java field, with or without a protobuf schema. */
final class MapFieldValidator {
    private MapFieldValidator() {
    }

    static void validateAssignment(TypeToken<?> resolvedMapType, Consumer<String> reportMismatch) {
        Class<?> fieldType = resolvedMapType.getRawType();
        MapImplementation implementation = MapImplementation.forFieldType(fieldType);
        if (cannotAssign(fieldType, implementation)) {
            reportMismatch.accept(
                    "declares map Java type " + resolvedMapType.getType().getTypeName()
                            + " which cannot accept parser-created " + implementation.implementationClass().getName()
                            + "; declare a compatible " + Map.class.getName() + " type"
            );
        } else if (implementation == MapImplementation.TREE_MAP && FieldMappingDefaults.mapKeyDefault(resolvedMapType) == null) {
            reportMismatch.accept("requires a sorted map key of type String, Boolean, Integer or Long: " + resolvedMapType);
        }
    }

    private static boolean cannotAssign(Class<?> fieldType, MapImplementation implementation) {
        return !fieldType.isAssignableFrom(implementation.implementationClass());
    }
}
