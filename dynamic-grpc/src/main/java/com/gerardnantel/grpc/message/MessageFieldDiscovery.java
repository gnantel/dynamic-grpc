package com.gerardnantel.grpc.message;

import static com.gerardnantel.grpc.message.MessageSchemaValidator.protobufNameFromTypeUrl;

import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.field.FieldMetadataFactory;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.gerardnantel.grpc.utils.ReflectionUtils;
import com.google.protobuf.UnknownFieldSet;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Selects numbered fields before discovery follows nested messages. Explicit numbers work without a schema; only ordinary fields on a
 * mapped message participate in name inference.
 */
public final class MessageFieldDiscovery {
    private final FieldMetadataFactory fieldMetadataFactory;
    private final Optional<ProtoSchema> schema;

    public MessageFieldDiscovery(FieldMetadataFactory fieldMetadataFactory, Optional<ProtoSchema> schema) {
        this.fieldMetadataFactory = fieldMetadataFactory;
        this.schema = schema;
    }

    void discoverFields(MessageMetadata message) {
        registerExplicitFields(message);
        schema.filter(ignored -> message.getRawType().isAnnotationPresent(ProtoMessage.class))
                .ifPresent(descriptors -> registerInferredFields(message, descriptors));
    }

    private void registerExplicitFields(MessageMetadata message) {
        ReflectionUtils.getDeclaredFieldsWithAnnotation(message.getRawType(), ProtoField.class)
                .forEach((field, annotation) -> addField(message, field, annotation.value()));
    }

    private void addField(MessageMetadata message, Field field, int number) {
        message.addField(fieldMetadataFactory.create(field, number, message));
    }

    private void registerInferredFields(MessageMetadata message, ProtoSchema descriptors) {
        List<Field> candidates = inferenceCandidates(message);
        if (candidates.isEmpty()) {
            return;
        }
        FieldNumberResolver resolver = createFieldNumberResolver(message, descriptors);
        for (Field field : candidates) {
            registerInferredField(message, field, resolver);
        }
    }

    private static List<Field> inferenceCandidates(MessageMetadata message) {
        return Arrays.stream(message.getRawType().getDeclaredFields())
                .filter(MessageFieldDiscovery::isInferenceCandidate)
                .filter(field -> field.getType() != UnknownFieldSet.class)
                .toList();
    }

    static boolean isInferenceCandidate(Field field) {
        return !isExcludedFromInference(field);
    }

    private static boolean isExcludedFromInference(Field field) {
        return Modifier.isStatic(field.getModifiers())
                || Modifier.isTransient(field.getModifiers())
                || field.isSynthetic()
                || field.isAnnotationPresent(ProtoField.class);
    }

    private static FieldNumberResolver createFieldNumberResolver(MessageMetadata message, ProtoSchema descriptors) {
        String name = protobufNameFromTypeUrl(message.getTypeUrl());
        return new FieldNumberResolver(descriptors.getMessageDescriptor(name));
    }

    private void registerInferredField(MessageMetadata message, Field field, FieldNumberResolver resolver) {
        int number = resolver.resolve(field);
        field.setAccessible(true);
        addField(message, field, number);
    }
}
