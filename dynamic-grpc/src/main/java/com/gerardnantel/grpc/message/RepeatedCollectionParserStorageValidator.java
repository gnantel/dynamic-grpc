package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.RepeatedElementPolicy;
import com.gerardnantel.grpc.field.RepeatedCollectionStorage;
import com.google.common.reflect.TypeToken;
import java.lang.reflect.Type;

/**
 * Validates repeated collection parser storage before discovered metadata is committed.
 */
final class RepeatedCollectionParserStorageValidator {
    private final MessageMetadataRegistry metadataRegistry;

    RepeatedCollectionParserStorageValidator(MessageMetadataRegistry metadataRegistry) {
        this.metadataRegistry = metadataRegistry;
    }

    void validate(Iterable<Type> messageTypes) {
        for (Type messageType : messageTypes) {
            validate(metadataRegistry.getForType(messageType));
        }
    }

    private static void validate(MessageMetadata messageMetadata) {
        for (FieldMetadata field : messageMetadata.getFields()) {
            validate(messageMetadata, field);
        }
    }

    private static void validate(MessageMetadata messageMetadata, FieldMetadata field) {
        TypeToken<?> declaredType = messageMetadata.resolveDeclaredFieldType(field);
        RepeatedCollectionStorage.validateParserStorage(field, declaredType.getType(), declaredType.getRawType());
        if (RepeatedElementPolicy.isUnsupportedNestedSetElement(field)) {
            RepeatedElementPolicy.validateParserElementNesting(field);
        }
    }
}
