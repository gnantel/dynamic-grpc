package com.gerardnantel.grpc.field.parser;

import com.gerardnantel.grpc.field.reader.IFieldReader;
import com.google.protobuf.CodedInputStream;
import java.io.IOException;
import java.lang.reflect.Field;

/**
 * Accumulates repeated protobuf values for assignment to a fixed-length Java array after message parsing.
 */
final class ArrayFieldParser<ElementType> implements IFieldParser {
    private final IFieldReader<ElementType> elementReader;
    private final Field field;
    private final Class<?> componentType;

    ArrayFieldParser(IFieldReader<ElementType> elementReader, Field field, Class<?> componentType) {
        this.elementReader = elementReader;
        this.field = field;
        this.componentType = componentType;
    }

    @Override
    public <MessageType> void parse(
            int tag,
            MessageType message,
            CodedInputStream input,
            RepeatedFieldParsingContext arrayParsingContext
    ) throws IOException {
        arrayParsingContext.append(field, message, componentType, elementReader.read(input));
    }
}
