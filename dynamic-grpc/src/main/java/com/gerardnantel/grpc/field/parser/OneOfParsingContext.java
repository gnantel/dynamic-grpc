package com.gerardnantel.grpc.field.parser;

import java.util.HashMap;
import java.util.Map;

/**
 * Tracks selected fields while parsing a protobuf oneof group.
 */
public class OneOfParsingContext {
    private final Map<String, OneOfFieldParser<?>> lastOneOfFieldParsersUsed = new HashMap<>();

    @SuppressWarnings("unchecked")
    public <MessageType, FieldType> void reportOneOfFieldParser(MessageType message, OneOfFieldParser<FieldType> fieldParser) {
        OneOfFieldParser<FieldType> lastFieldParserUsed = (OneOfFieldParser<FieldType>) lastOneOfFieldParsersUsed.get(
                fieldParser.getOneOfName()
        );
        if (lastFieldParserUsed != null) {
            lastFieldParserUsed.clear(message);
        }
        lastOneOfFieldParsersUsed.put(fieldParser.getOneOfName(), fieldParser);
    }
}
