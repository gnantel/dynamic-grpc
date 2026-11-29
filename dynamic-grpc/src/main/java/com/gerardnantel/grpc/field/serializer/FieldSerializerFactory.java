package com.gerardnantel.grpc.field.serializer;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.writer.FieldWriterFactory;
import com.gerardnantel.grpc.field.writer.IFieldWriter;
import com.gerardnantel.grpc.message.MessageMetadata;
import com.gerardnantel.grpc.message.MessageMetadataRegistry;
import java.util.List;
import java.util.Map;

/** Selects a protobuf field serializer from field metadata. */
public class FieldSerializerFactory {
    private final MessageMetadataRegistry messageMetadataRegistry;
    private final FieldWriterFactory fieldWriterFactory;

    public FieldSerializerFactory(
            MessageMetadataRegistry messageMetadataRegistry, FieldWriterFactory fieldWriterFactory) {
        this.messageMetadataRegistry = messageMetadataRegistry;
        this.fieldWriterFactory = fieldWriterFactory;
    }

    public IFieldSerializer create(FieldMetadata fieldMetadata) {
        if (fieldMetadata.isAny()) {
            return createAnyFieldSerializer(fieldMetadata);
        }

        if (List.class.isAssignableFrom(fieldMetadata.getField().getType())) {
            if (fieldMetadata.getProtoBufType().isPackable()) {
                return createPackedListFieldSerializer(fieldMetadata);
            }
            return createListFieldSerializer(fieldMetadata);
        }

        if (Map.class.isAssignableFrom(fieldMetadata.getField().getType())) {
            return createMapListFieldSerializer(fieldMetadata);
        }

        return createFieldSerializer(fieldMetadata);
    }

    private IFieldSerializer createPackedListFieldSerializer(FieldMetadata fieldMetadata) {
        if (fieldMetadata.getProtoBufType().isFixedSize()) {
            return createPackedFixedListFieldSerializer(fieldMetadata);
        }
        return createPackedVariableListFieldSerializer(fieldMetadata);
    }

    private <ElementType> PackedFixedListFieldSerializer<ElementType> createPackedFixedListFieldSerializer(
            FieldMetadata fieldMetadata) {
        IFieldWriter<ElementType> fieldWriter = fieldWriterFactory.create(fieldMetadata);
        return new PackedFixedListFieldSerializer<>(
                fieldMetadata.getField(), fieldMetadata.getFieldNumber(), fieldWriter);
    }

    private <ElementType> PackedVariableListFieldSerializer<ElementType> createPackedVariableListFieldSerializer(
            FieldMetadata fieldMetadata) {
        IFieldWriter<ElementType> fieldWriter = fieldWriterFactory.create(fieldMetadata);
        return new PackedVariableListFieldSerializer<>(
                fieldMetadata.getField(), fieldMetadata.getFieldNumber(), fieldWriter);
    }

    private <ElementType> ListFieldSerializer<ElementType> createListFieldSerializer(FieldMetadata fieldMetadata) {
        IFieldWriter<ElementType> fieldWriter = fieldWriterFactory.create(fieldMetadata);
        return new ListFieldSerializer<>(fieldMetadata.getField(), fieldMetadata.getTag(), fieldWriter);
    }

    private <KeyType, ValueType> MapFieldSerializer<KeyType, ValueType> createMapListFieldSerializer(
            FieldMetadata fieldMetadata) {
        MessageMetadata messageMetadata = messageMetadataRegistry.getForType(fieldMetadata.getEffectiveResolvedType());
        FieldMetadata keyFieldMetadata = messageMetadata.getFields().get(0);
        IFieldWriter<KeyType> keyFieldWriter = fieldWriterFactory.create(keyFieldMetadata);
        FieldMetadata valueFieldMetadata = messageMetadata.getFields().get(1);
        IFieldWriter<ValueType> valueFieldWriter = fieldWriterFactory.create(valueFieldMetadata);
        return new MapFieldSerializer<>(
                fieldMetadata.getField(),
                fieldMetadata.getFieldNumber(),
                keyFieldMetadata.getTag(),
                valueFieldMetadata.getTag(),
                keyFieldWriter,
                valueFieldWriter);
    }

    private AnyFieldSerializer createAnyFieldSerializer(FieldMetadata fieldMetadata) {
        AnyFieldSerializer anyFieldSerializer = new AnyFieldSerializer(fieldMetadata.getTag());
        anyFieldSerializer.addFieldSerializer(fieldMetadata.getTypeUrl(), createFieldSerializer(fieldMetadata));
        return anyFieldSerializer;
    }

    private <FieldType> ConfigurableFieldSerializer<FieldType> createFieldSerializer(FieldMetadata fieldMetadata) {
        IFieldWriter<FieldType> fieldWriter = fieldWriterFactory.create(fieldMetadata);
        boolean writeDefaults = fieldMetadata.isOneOf();
        boolean writeTags = !fieldMetadata.isAny();
        return new ConfigurableFieldSerializer<>(
                fieldMetadata.getField(), fieldMetadata.getTag(), fieldWriter, writeDefaults, writeTags);
    }
}
