package com.gerardnantel.grpc.field.serializer;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.FieldMappingDefaults;
import com.gerardnantel.grpc.field.writer.FieldWriterFactory;
import com.gerardnantel.grpc.field.writer.IFieldWriter;
import com.gerardnantel.grpc.message.MessageMetadata;
import com.gerardnantel.grpc.message.MessageMetadataRegistry;
import com.google.protobuf.UnknownFieldSet;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/**
 * Selects a protobuf field serializer from field metadata.
 */
public class FieldSerializerFactory {
    private final MessageMetadataRegistry messageMetadataRegistry;
    private final FieldWriterFactory fieldWriterFactory;

    public FieldSerializerFactory(MessageMetadataRegistry messageMetadataRegistry, FieldWriterFactory fieldWriterFactory) {
        this.messageMetadataRegistry = messageMetadataRegistry;
        this.fieldWriterFactory = fieldWriterFactory;
    }

    public static Function<Object, UnknownFieldSet> createUnknownFieldReader(Field target) {
        FieldValueReader<UnknownFieldSet> reader = new FieldValueReader<>(target, UnknownFieldSet.class);
        return message -> Objects.requireNonNullElse(reader.read(message), UnknownFieldSet.getDefaultInstance());
    }

    public IFieldSerializer create(FieldMetadata fieldMetadata) {
        if (fieldMetadata.isAny()) {
            return createAnyFieldSerializer(fieldMetadata);
        }

        if (fieldMetadata.isRepeated()) {
            if (fieldMetadata.getProtoBufType().isPackable()) {
                return createPackedRepeatedFieldSerializer(fieldMetadata);
            }
            return createRepeatedFieldSerializer(fieldMetadata);
        }

        if (fieldMetadata.isMap()) {
            return createMapListFieldSerializer(fieldMetadata);
        }

        return createFieldSerializer(fieldMetadata);
    }

    private AnyFieldSerializer createAnyFieldSerializer(FieldMetadata fieldMetadata) {
        AnyFieldSerializer anyFieldSerializer = new AnyFieldSerializer(fieldMetadata.getTag());
        anyFieldSerializer.addFieldSerializer(fieldMetadata.getTypeUrl(), createFieldSerializer(fieldMetadata));
        return anyFieldSerializer;
    }

    @SuppressWarnings("unchecked")
    private <FieldType> ConfigurableFieldSerializer<FieldType> createFieldSerializer(FieldMetadata fieldMetadata) {
        IFieldWriter<FieldType> fieldWriter = fieldWriterFactory.create(fieldMetadata);
        FieldValueReader<FieldType> fieldReader = createEffectiveRawTypeFieldReader(fieldMetadata);
        boolean writeDefaults = fieldMetadata.isOneOf();
        boolean writeTags = !fieldMetadata.isAny();
        FieldType mappingDefault = (FieldType) FieldMappingDefaults.getDefaultValue(fieldMetadata);
        return new ConfigurableFieldSerializer<>(
                fieldReader,
                fieldMetadata.getTag(),
                fieldWriter,
                mappingDefault,
                writeDefaults,
                writeTags
        );
    }

    private <FieldType> FieldValueReader<FieldType> createEffectiveRawTypeFieldReader(FieldMetadata fieldMetadata) {
        return new FieldValueReader<>(fieldMetadata.getField(), castFieldType(fieldMetadata.getEffectiveRawType()));
    }

    @SuppressWarnings("unchecked")
    private <FieldType> Class<FieldType> castFieldType(Class<?> fieldType) {
        return (Class<FieldType>) fieldType;
    }

    private IFieldSerializer createPackedRepeatedFieldSerializer(FieldMetadata fieldMetadata) {
        if (fieldMetadata.getProtoBufType().isFixedSize()) {
            return createPackedFixedRepeatedFieldSerializer(fieldMetadata);
        }
        return createPackedVariableRepeatedFieldSerializer(fieldMetadata);
    }

    @SuppressWarnings("unchecked")
    private <ElementType> PackedFixedRepeatedFieldSerializer<ElementType> createPackedFixedRepeatedFieldSerializer(
            FieldMetadata fieldMetadata
    ) {
        IFieldWriter<ElementType> fieldWriter = fieldWriterFactory.create(fieldMetadata);
        RepeatedFieldValueReader<ElementType> fieldReader = createRepeatedFieldReader(fieldMetadata);
        ElementType mappingDefault = (ElementType) FieldMappingDefaults.getDefaultValue(fieldMetadata);
        return new PackedFixedRepeatedFieldSerializer<>(
                fieldReader,
                fieldMetadata.getFieldNumber(),
                fieldWriter,
                mappingDefault
        );
    }

    private <ElementType> RepeatedFieldValueReader<ElementType> createRepeatedFieldReader(FieldMetadata fieldMetadata) {
        return new RepeatedFieldValueReader<>(
                fieldMetadata.getField(),
                castFieldType(fieldMetadata.getEffectiveRawType())
        );
    }

    private <ElementType> PackedVariableRepeatedFieldSerializer<ElementType> createPackedVariableRepeatedFieldSerializer(
            FieldMetadata fieldMetadata
    ) {
        IFieldWriter<ElementType> fieldWriter = fieldWriterFactory.create(fieldMetadata);
        RepeatedFieldValueReader<ElementType> fieldReader = createRepeatedFieldReader(fieldMetadata);
        return new PackedVariableRepeatedFieldSerializer<>(fieldReader, fieldMetadata.getFieldNumber(), fieldWriter);
    }

    private <ElementType> RepeatedFieldSerializer<ElementType> createRepeatedFieldSerializer(FieldMetadata fieldMetadata) {
        IFieldWriter<ElementType> fieldWriter = fieldWriterFactory.create(fieldMetadata);
        RepeatedFieldValueReader<ElementType> fieldReader = createRepeatedFieldReader(fieldMetadata);
        return new RepeatedFieldSerializer<>(fieldReader, fieldMetadata.getTag(), fieldWriter);
    }

    private <KeyType, ValueType> MapFieldSerializer<KeyType, ValueType> createMapListFieldSerializer(FieldMetadata fieldMetadata) {
        MessageMetadata messageMetadata = messageMetadataRegistry.getForType(fieldMetadata.getEffectiveResolvedType());
        FieldMetadata keyFieldMetadata = messageMetadata.getFields().get(0);
        IFieldWriter<KeyType> keyFieldWriter = fieldWriterFactory.create(keyFieldMetadata);
        FieldMetadata valueFieldMetadata = messageMetadata.getFields().get(1);
        IFieldWriter<ValueType> valueFieldWriter = fieldWriterFactory.create(valueFieldMetadata);
        FieldValueReader<Map<KeyType, ValueType>> fieldReader = createMapFieldReader(fieldMetadata);
        return new MapFieldSerializer<>(
                fieldReader,
                fieldMetadata.getFieldNumber(),
                keyFieldMetadata.getTag(),
                valueFieldMetadata.getTag(),
                keyFieldWriter,
                valueFieldWriter
        );
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private <KeyType, ValueType> FieldValueReader<Map<KeyType, ValueType>> createMapFieldReader(FieldMetadata fieldMetadata) {
        return new FieldValueReader<>(fieldMetadata.getField(), (Class) Map.class);
    }
}
