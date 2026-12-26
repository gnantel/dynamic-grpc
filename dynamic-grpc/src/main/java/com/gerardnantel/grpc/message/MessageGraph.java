package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Visits each resolved type once per binding, including cached types that may previously have been used only for serialization.
 */
final class MessageGraph {
    private final MessageMetadataRegistry registry;
    private final Set<Type> visited = new HashSet<>();

    MessageGraph(MessageMetadataRegistry registry) {
        this.registry = registry;
    }

    void visit(Type type, Consumer<MessageMetadata> check) {
        if (visited.add(type)) {
            MessageMetadata message = registry.getForType(type);
            check.accept(message);
            message.getFields()
                    .stream()
                    .filter(FieldMetadata::referencesMessage)
                    .map(FieldMetadata::getEffectiveResolvedType)
                    .forEach(child -> visit(child, check));
        }
    }
}
