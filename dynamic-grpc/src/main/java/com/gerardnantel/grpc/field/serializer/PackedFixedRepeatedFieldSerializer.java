package com.gerardnantel.grpc.field.serializer;

import com.gerardnantel.grpc.field.writer.IFieldWriter;
import com.gerardnantel.grpc.field.serializer.RepeatedFieldValueReader.IndexedRepeatedValues;
import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.WireFormat;
import java.io.IOException;

/**
 * Serializes fixed-width repeated list or array values using packed protobuf encoding.
 */
class PackedFixedRepeatedFieldSerializer<ElementType> implements IFieldSerializer {
    private final RepeatedFieldValueReader<ElementType> fieldReader;
    private final int fieldNumber;
    private final IFieldWriter<ElementType> elementWriter;

    private final int tagSize;
    private final int elementSize;

    PackedFixedRepeatedFieldSerializer(
            RepeatedFieldValueReader<ElementType> fieldReader,
            int fieldNumber,
            IFieldWriter<ElementType> elementWriter,
            ElementType mappingDefault
    ) {
        this.fieldReader = fieldReader;
        this.fieldNumber = fieldNumber;
        this.elementWriter = elementWriter;

        tagSize = CodedOutputStream.computeTagSize(fieldNumber);
        elementSize = elementWriter.getSerializedSize(mappingDefault);
    }

    @Override
    public <MessageType> void serialize(MessageType message, CodedOutputStream output) throws IOException {
        IndexedRepeatedValues<ElementType> values = fieldReader.read(message);
        if (values == null || values.isEmpty()) {
            return;
        }

        output.writeTag(fieldNumber, WireFormat.WIRETYPE_LENGTH_DELIMITED);
        output.writeUInt32NoTag(elementSize * values.size());
        for (int index = 0; index < values.size(); index++) {
            elementWriter.write(values.get(index), output);
        }
    }

    @Override
    public <MessageType> int getSerializedSize(MessageType message) {
        IndexedRepeatedValues<ElementType> values = fieldReader.read(message);
        if (values == null || values.isEmpty()) {
            return 0;
        }

        int dataSize = elementSize * values.size();
        return tagSize + CodedOutputStream.computeInt32SizeNoTag(dataSize) + dataSize;
    }
}
