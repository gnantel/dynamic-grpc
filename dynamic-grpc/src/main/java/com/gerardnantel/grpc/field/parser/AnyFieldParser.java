package com.gerardnantel.grpc.field.parser;

import com.google.protobuf.ByteString;
import com.google.protobuf.CodedInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Parses protobuf Any fields using type-URL-specific message parsers.
 */
public class AnyFieldParser implements IFieldParser {
    private final Map<String, IFieldParser> parsersByTypeUrl = new HashMap<>();

    @Override
    public <MessageType> void parse(MessageParsingContext<MessageType> parsingContext) throws IOException {
        CodedInputStream input = parsingContext.input();
        int length = input.readRawVarint32();
        int oldLimit = input.pushLimit(length);
        // TODO: Recursion depth

        String typeUrl = null;
        ByteString bytes = null;
        while (input.getBytesUntilLimit() > 0) {
            switch (input.readTag()) {
                case 10:
                    typeUrl = input.readStringRequireUtf8();
                    break;
                case 18:
                    bytes = input.readBytes();
                    break;
                default:
                    // TODO: How to handle unknown fields in an Any? Like any other case?
                    throw new IllegalStateException("Unknown field in Any message");
            }
        }

        IFieldParser fieldParser = parsersByTypeUrl.get(typeUrl);
        if ((fieldParser != null) && (bytes != null)) {
            parsingContext.parseWithInput(fieldParser, bytes.newCodedInput());
        }

        input.popLimit(oldLimit);
    }

    public void addFieldParser(String typeUrl, IFieldParser parser) {
        if (parser instanceof OneOfFieldParser) {
            parser = ((OneOfFieldParser) parser).getDelegateParser();
        }
        if (parser instanceof AnyFieldParser) {
            parsersByTypeUrl.putAll(((AnyFieldParser) parser).parsersByTypeUrl);
        } else {
            parsersByTypeUrl.put(typeUrl, parser);
        }
    }
}
