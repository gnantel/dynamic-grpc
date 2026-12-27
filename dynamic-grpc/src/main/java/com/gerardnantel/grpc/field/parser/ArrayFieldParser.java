package com.gerardnantel.grpc.field.parser;

import com.gerardnantel.grpc.field.reader.IFieldReader;
import com.gerardnantel.grpc.field.setter.DecodedFieldAccessor;
import java.io.IOException;

/**
 * Accumulates repeated protobuf values for assignment to a fixed-length Java array after message parsing.
 */
final class ArrayFieldParser<ElementType> implements IFieldParser {
    private final IFieldReader<ElementType> elementReader;
    private final DecodedFieldAccessor field;
    private final Class<?> componentType;

    ArrayFieldParser(IFieldReader<ElementType> elementReader, DecodedFieldAccessor field, Class<?> componentType) {
        this.elementReader = elementReader;
        this.field = field;
        this.componentType = componentType;
    }

    @Override
    public <MessageType> void parse(MessageParsingContext<MessageType> parsingContext) throws IOException {
        parsingContext.appendArrayElement(field, componentType, elementReader.read(parsingContext.input()));
    }
}
