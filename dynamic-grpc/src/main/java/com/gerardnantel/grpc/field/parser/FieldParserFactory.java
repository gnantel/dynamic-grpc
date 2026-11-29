package com.gerardnantel.grpc.field.parser;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.reader.FieldReaderFactory;
import com.gerardnantel.grpc.field.reader.IFieldReader;
import com.gerardnantel.grpc.field.setter.FieldSetterFactory;
import com.gerardnantel.grpc.field.setter.IFieldSetter;
import com.gerardnantel.grpc.utils.ReflectionUtils;
import java.util.List;

/**
 * Factory for {@link FieldParser} instances.
 */
public class FieldParserFactory {
    private final FieldReaderFactory fieldReaderFactory;
    private final FieldSetterFactory fieldSetterFactory;

    public FieldParserFactory(FieldReaderFactory fieldReaderFactory, FieldSetterFactory fieldSetterFactory) {
        this.fieldReaderFactory = fieldReaderFactory;
        this.fieldSetterFactory = fieldSetterFactory;
    }

    public <FieldType> IFieldParser create(FieldMetadata field) {
        IFieldReader<FieldType> fieldReader = fieldReaderFactory.create(field);
        IFieldSetter<FieldType> fieldSetter = fieldSetterFactory.create(field);
        IFieldParser fieldParser = create(field, fieldReader, fieldSetter);
        return wrapWithOneOfIfNecessary(field, fieldParser, fieldSetter);
    }

    private <FieldType> IFieldParser create(FieldMetadata field, IFieldReader<FieldType> fieldReader, IFieldSetter<FieldType> fieldSetter) {
        if (isPackedRepeatedField(field)) {
            return new PackedListFieldParser<>(fieldReader, fieldSetter);
        }
        return wrapWithAnyIfNecessary(field, new FieldParser<>(fieldReader, fieldSetter));
    }

    private boolean isPackedRepeatedField(FieldMetadata field) {
        return isListField(field) && hasPackableElementType(field);
    }

    private boolean isListField(FieldMetadata field) {
        return List.class.isAssignableFrom(field.getField().getType());
    }

    private boolean hasPackableElementType(FieldMetadata field) {
        return ReflectionUtils.anyAssignableFrom(field.getEffectiveRawType(), Number.class, Boolean.class, Enum.class);
    }

    private <FieldType> IFieldParser wrapWithAnyIfNecessary(FieldMetadata field, FieldParser<FieldType> fieldParser) {
        if (field.isAny()) {
            AnyFieldParser anyFieldParser = new AnyFieldParser();
            anyFieldParser.addFieldParser(field.getTypeUrl(), fieldParser);
            return anyFieldParser;
        }
        return fieldParser;
    }

    private <FieldType> IFieldParser wrapWithOneOfIfNecessary(
            FieldMetadata field,
            IFieldParser fieldParser,
            IFieldSetter<FieldType> fieldSetter
    ) {
        if (field.isOneOf()) {
            return new OneOfFieldParser<>(field.getOneOfName(), fieldParser, fieldSetter);
        }
        return fieldParser;
    }
}
