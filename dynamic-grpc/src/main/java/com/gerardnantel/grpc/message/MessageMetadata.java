package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.setter.DecodedFieldAccessor;
import com.google.common.reflect.TypeToken;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Describes a mapped Java message type and its protobuf fields.
 *
 * <p>
 * Instances are equal when they describe the same resolved Java {@link Type}. The protobuf type URL and discovered fields do not
 * participate in equality.
 */
public final class MessageMetadata {
    private final Class<?> rawType;
    private final Type type;
    private final String typeUrl;
    private final Optional<Field> unknownFieldTarget;
    private final Optional<RecordConstructor<?>> recordConstructor;
    private final Optional<ExplicitConstructor<?>> explicitConstructor;

    private final List<FieldMetadata> fields = new ArrayList<>();

    MessageMetadata(Class<?> rawType, Type type, String typeUrl) {
        this(
                rawType,
                type,
                typeUrl,
                UnknownFieldDiscovery.findTarget(rawType),
                rawType.isRecord() ? Optional.of(new RecordConstructor<>(rawType)) : Optional.empty(),
                ExplicitConstructor.find(rawType)
        );
    }

    private MessageMetadata(
            Class<?> rawType,
            Type type,
            String typeUrl,
            Optional<Field> unknownFieldTarget,
            Optional<RecordConstructor<?>> recordConstructor,
            Optional<ExplicitConstructor<?>> explicitConstructor
    ) {
        this.rawType = rawType;
        this.type = type;
        this.typeUrl = typeUrl;
        this.unknownFieldTarget = unknownFieldTarget;
        this.recordConstructor = recordConstructor;
        this.explicitConstructor = explicitConstructor;
    }

    MessageMetadata copyForValidation() {
        MessageMetadata copy = new MessageMetadata(rawType, type, typeUrl, unknownFieldTarget, recordConstructor, explicitConstructor);
        fields.forEach(copy::addField);
        return copy;
    }

    void addField(FieldMetadata field) {
        fields.add(field);
    }

    FieldMetadata getFieldMetadata(Field reflectedField) {
        return fields
                .stream()
                .filter(fieldMetadata -> fieldMetadata.getField().equals(reflectedField))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Message metadata does not contain field " + reflectedField));
    }

    void replaceValidatedField(FieldMetadata original, FieldMetadata validated) {
        if (original == validated) {
            return;
        }
        int fieldIndex = fields.indexOf(original);
        if (fieldIndex < 0) {
            throw new IllegalStateException("Message metadata does not contain field " + original.getField());
        }
        fields.set(fieldIndex, validated);
    }

    Class<?> getRawType() {
        return rawType;
    }

    public Type getType() {
        return type;
    }

    @SuppressWarnings("UnstableApiUsage")
    TypeToken<?> resolveDeclaredFieldType(FieldMetadata field) {
        return TypeToken.of(type).resolveType(field.getField().getGenericType());
    }

    String getTypeUrl() {
        return typeUrl;
    }

    Optional<Field> unknownFieldTarget() {
        return unknownFieldTarget;
    }

    Optional<FieldMetadata> fieldForNumber(int fieldNumber) {
        List<FieldMetadata> matchingFields = fieldsByNumber().get(fieldNumber);
        if (matchingFields == null || matchingFields.size() != 1) {
            return Optional.empty();
        }
        return Optional.of(matchingFields.get(0));
    }

    Map<Integer, List<FieldMetadata>> fieldsByNumber() {
        return getFields().stream().collect(Collectors.groupingBy(FieldMetadata::getFieldNumber, LinkedHashMap::new, Collectors.toList()));
    }

    public List<FieldMetadata> getFields() {
        return fields.stream().sorted(Comparator.comparingInt(FieldMetadata::getFieldNumber)).collect(Collectors.toList());
    }

    boolean hasExplicitConstructor() {
        return explicitConstructor.isPresent();
    }

    void bindExplicitConstructor() {
        explicitConstructor.ifPresent(constructor -> constructor.bind(this));
    }

    Optional<RecordConstructor<?>> recordConstructor() {
        return recordConstructor;
    }

    Optional<ExplicitConstructor<?>> explicitConstructor() {
        return explicitConstructor;
    }

    DecodedFieldAccessor decodedFieldAccessor(Field field) {
        if (explicitConstructor.isPresent()) {
            return new DecodedFieldAccessor(field, explicitConstructor.get().argumentIndex(field));
        }
        return new DecodedFieldAccessor(field);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        MessageMetadata that = (MessageMetadata) o;
        return type.equals(that.type);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(type);
    }
}
