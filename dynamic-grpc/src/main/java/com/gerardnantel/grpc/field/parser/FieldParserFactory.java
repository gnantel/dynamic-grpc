package com.gerardnantel.grpc.field.parser;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.reader.FieldReaderFactory;
import com.gerardnantel.grpc.field.reader.IFieldReader;
import com.gerardnantel.grpc.field.setter.DecodedFieldAccessor;
import com.gerardnantel.grpc.field.setter.FieldSetterFactory;
import com.gerardnantel.grpc.field.setter.IFieldSetter;
import com.google.common.reflect.TypeToken;

/** Creates and composes field parsers from protobuf field metadata. */
public class FieldParserFactory {
    private final FieldReaderFactory fieldReaderFactory;
    private final FieldSetterFactory fieldSetterFactory;

    public FieldParserFactory(FieldReaderFactory fieldReaderFactory, FieldSetterFactory fieldSetterFactory) {
        this.fieldReaderFactory = fieldReaderFactory;
        this.fieldSetterFactory = fieldSetterFactory;
    }

    public <FieldType> IFieldParser create(FieldMetadata field, TypeToken<?> resolvedFieldType) {
        return create(field, resolvedFieldType, new DecodedFieldAccessor(field.getField()));
    }

    public <FieldType> IFieldParser create(
            FieldMetadata field,
            TypeToken<?> resolvedFieldType,
            DecodedFieldAccessor accessor
    ) {
        IFieldReader<FieldType> fieldReader = fieldReaderFactory.create(field);
        IFieldSetter<FieldType> fieldSetter = fieldSetterFactory.create(field.getField(), resolvedFieldType, accessor);
        IFieldParser fieldParser = createElementParser(field, fieldReader, fieldSetter, accessor);
        fieldParser = wrapWithAnyIfNecessary(field, fieldParser);
        if (field.acceptsPackedEncoding()) {
            fieldParser = new PackedRepeatedFieldParser(fieldParser);
        }
        return wrapWithOneOfIfNecessary(field, fieldParser, fieldSetter);
    }

    private static <FieldType> IFieldParser createElementParser(
            FieldMetadata field,
            IFieldReader<FieldType> fieldReader,
            IFieldSetter<FieldType> fieldSetter,
            DecodedFieldAccessor accessor
    ) {
        if (field.isRepeatedArray()) {
            return new ArrayFieldParser<>(fieldReader, accessor, field.getEffectiveRawType());
        }
        return new FieldParser<>(fieldReader, fieldSetter);
    }

    private IFieldParser wrapWithAnyIfNecessary(FieldMetadata field, IFieldParser fieldParser) {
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
