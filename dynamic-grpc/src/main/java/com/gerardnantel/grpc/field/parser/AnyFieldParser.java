package com.gerardnantel.grpc.field.parser;

import com.google.protobuf.ByteString;
import com.google.protobuf.CodedInputStream;
import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.WireFormat;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Selects a mapped payload by its Any type URL. The payload can precede the URL on the wire, so decoding waits until the entire envelope
 * has been read.
 */
public class AnyFieldParser implements IFieldParser {
    private final Map<String, IFieldParser> parsersByTypeUrl = new HashMap<>();

    @Override
    public <MessageType> void parse(MessageParsingContext<MessageType> parsingContext) throws IOException {
        CodedInputStream input = parsingContext.input();
        int oldLimit = input.pushLimit(input.readRawVarint32());
        try {
            parseEnvelope(parsingContext);
        } finally {
            input.popLimit(oldLimit);
        }
    }

    private void parseEnvelope(MessageParsingContext<?> parsingContext) throws IOException {
        CodedInputStream input = parsingContext.input();
        String typeUrl = null;
        ByteString bytes = null;
        while (input.getBytesUntilLimit() > 0) {
            int tag = input.readTag();
            switch (tag) {
                case 0 -> throw new InvalidProtocolBufferException("Truncated Any envelope");
                case 10 -> typeUrl = input.readStringRequireUtf8();
                case 18 -> bytes = input.readBytes();
                default -> skipUnknownEnvelopeField(parsingContext, tag);
            }
        }

        IFieldParser fieldParser = parsersByTypeUrl.get(typeUrl);
        if (fieldParser != null && bytes != null) {
            parsingContext.parseWithInput(fieldParser, bytes.newCodedInput());
        }
    }

    private static void skipUnknownEnvelopeField(MessageParsingContext<?> parsingContext, int tag) throws IOException {
        if (WireFormat.getTagFieldNumber(tag) <= 2) {
            throw new InvalidProtocolBufferException("Invalid wire type for Any envelope field");
        }
        parsingContext.skipUnknownField(tag);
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
