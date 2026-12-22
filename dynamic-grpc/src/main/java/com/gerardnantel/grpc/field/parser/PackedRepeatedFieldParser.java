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
    public <MessageType> void parse(
            int tag,
            MessageType message,
            CodedInputStream input,
            RepeatedFieldParsingContext arrayParsingContext
    ) throws IOException {
        if (WireFormat.getTagWireType(tag) != WireFormat.WIRETYPE_LENGTH_DELIMITED) {
            elementParser.parse(tag, message, input, arrayParsingContext);
            return;
        }
        parsePackedValues(tag, message, input, arrayParsingContext);
    }

    private <MessageType> void parsePackedValues(
            int tag,
            MessageType message,
            CodedInputStream input,
            RepeatedFieldParsingContext arrayParsingContext
    ) throws IOException {
        int length = input.readRawVarint32();
        int oldLimit = input.pushLimit(length);
        while (input.getBytesUntilLimit() > 0) {
            elementParser.parse(tag, message, input, arrayParsingContext);
        }
        input.popLimit(oldLimit);
    }
}
