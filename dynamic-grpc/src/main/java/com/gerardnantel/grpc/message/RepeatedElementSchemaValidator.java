package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.RepeatedElementPolicy;
import com.gerardnantel.grpc.field.RepeatedCollectionStorage;
import com.google.common.reflect.TypeToken;

/**
 * Validates equality and nesting constraints for one repeated Java element type.
 */
final class RepeatedElementSchemaValidator {
    private final TypeToken<?> elementType;
    private final RepeatedCollectionStorage collectionStorage;
    private final MessageFieldValidation fieldValidation;

    RepeatedElementSchemaValidator(
            TypeToken<?> elementType,
            RepeatedCollectionStorage collectionStorage,
            MessageFieldValidation fieldValidation
    ) {
        this.elementType = elementType;
        this.collectionStorage = collectionStorage;
        this.fieldValidation = fieldValidation;
    }

    void validate() {
        validateSetElementEquality();
        validateNestedRepeatedElement();
    }

    private void validateSetElementEquality() {
        if (!isByteArraySet()) {
            return;
        }
        fieldValidation.addMismatch(collectionStorage.byteArraySetMessage());
    }

    private boolean isByteArraySet() {
        return collectionStorage != null && collectionStorage.isByteArraySet(elementType.getRawType());
    }

    private void validateNestedRepeatedElement() {
        if (!isNestedRepeatedElement()) {
            return;
        }
        fieldValidation.addMismatch(RepeatedElementPolicy.nestedElementMessage(elementType.getType()));
    }

    private boolean isNestedRepeatedElement() {
        return RepeatedElementPolicy.isNestedElementType(elementType.getRawType());
    }
}
