package com.gerardnantel.grpc.field.parser;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.reader.FieldReaderFactory;
import com.gerardnantel.grpc.field.reader.IFieldReader;
import com.gerardnantel.grpc.field.setter.FieldSetterFactory;
import com.gerardnantel.grpc.field.setter.IFieldSetter;
import com.google.protobuf.UnknownFieldSet;
import java.lang.reflect.Field;
import java.util.function.Supplier;

/** Creates and composes field parsers from protobuf field metadata. */
public class FieldParserFactory {
    private final FieldReaderFactory fieldReaderFactory;
    private final FieldSetterFactory fieldSetterFactory;

    public FieldParserFactory(FieldReaderFactory fieldReaderFactory, FieldSetterFactory fieldSetterFactory) {
        this.fieldReaderFactory = fieldReaderFactory;
        this.fieldSetterFactory = fieldSetterFactory;
    }

    public Supplier<IUnknownFieldParser> unknownFieldParsersFor(Field target) {
        IFieldSetter<UnknownFieldSet> setter = fieldSetterFactory.create(target);
        return () -> IUnknownFieldParser.preserving(setter);
    }

    public <FieldType> IFieldParser create(FieldMetadata field) {
        IFieldReader<FieldType> fieldReader = fieldReaderFactory.create(field);
        IFieldSetter<FieldType> fieldSetter = fieldSetterFactory.create(field.getField());
        IFieldParser fieldParser = createElementParser(field, fieldReader, fieldSetter);
        fieldParser = wrapWithAnyIfNecessary(field, fieldParser);
        if (isPackedRepeatedField(field)) {
            fieldParser = new PackedRepeatedFieldParser(fieldParser);
        }
        return wrapWithOneOfIfNecessary(field, fieldParser, fieldSetter);
    }

    private <FieldType> IFieldParser createElementParser(
            FieldMetadata field,
            IFieldReader<FieldType> fieldReader,
            IFieldSetter<FieldType> fieldSetter
    ) {
        if (field.isRepeatedArray()) {
            return new ArrayFieldParser<>(fieldReader, field.getField(), field.getEffectiveRawType());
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

    private boolean isPackedRepeatedField(FieldMetadata field) {
        return field.isRepeated() && field.getProtoBufType().isPackable();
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
