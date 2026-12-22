package com.gerardnantel.grpc.field.parser;

import com.google.protobuf.CodedInputStream;
import com.google.protobuf.WireFormat;
import java.io.IOException;

/** Parses packed and unpacked repeated protobuf fields. */
final class PackedRepeatedFieldParser implements IFieldParser {
    private final IFieldParser elementParser;

    PackedRepeatedFieldParser(IFieldParser elementParser) {
        this.elementParser = elementParser;
    }

    @Override
    public <MessageType> void parse(MessageParsingContext<MessageType> parsingContext) throws IOException {
        if (WireFormat.getTagWireType(parsingContext.tag()) != WireFormat.WIRETYPE_LENGTH_DELIMITED) {
            elementParser.parse(parsingContext);
            return;
        }
        elementParser.fieldEncountered(parsingContext);
        parsePackedValues(parsingContext);
    }

    private <MessageType> void parsePackedValues(MessageParsingContext<MessageType> parsingContext) throws IOException {
        CodedInputStream input = parsingContext.input();
        int length = input.readRawVarint32();
        int oldLimit = input.pushLimit(length);
        while (input.getBytesUntilLimit() > 0) {
            elementParser.parse(parsingContext);
        }
        input.popLimit(oldLimit);
    }
}
