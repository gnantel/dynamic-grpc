package com.gerardnantel.grpc.field.serializer;

import com.gerardnantel.grpc.field.writer.IFieldWriter;
import com.gerardnantel.grpc.field.serializer.RepeatedFieldValueReader.IndexedRepeatedValues;
import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.WireFormat;
import java.io.IOException;

/**
 * Serializes variable-width repeated list or array values using packed protobuf encoding.
 */
class PackedVariableRepeatedFieldSerializer<ElementType> implements IFieldSerializer {
    private final RepeatedFieldValueReader<ElementType> fieldReader;
    private final int fieldNumber;
    private final IFieldWriter<ElementType> elementWriter;

    private final int tagSize;

    PackedVariableRepeatedFieldSerializer(
            RepeatedFieldValueReader<ElementType> fieldReader,
            int fieldNumber,
            IFieldWriter<ElementType> elementWriter
    ) {
        this.fieldReader = fieldReader;
        this.fieldNumber = fieldNumber;
        this.elementWriter = elementWriter;

        tagSize = CodedOutputStream.computeTagSize(fieldNumber);
    }

    @Override
    public <MessageType> void serialize(MessageType message, CodedOutputStream output) throws IOException {
        IndexedRepeatedValues<ElementType> values = fieldReader.read(message);
        if (values == null || values.isEmpty()) {
            return;
        }

        output.writeTag(fieldNumber, WireFormat.WIRETYPE_LENGTH_DELIMITED);

        // TODO: Remember data size from getSerializedSize()?
        // Can't memoize if instance used by more than one thread simultaneously
        int dataSize = 0;
        for (int index = 0; index < values.size(); index++) {
            dataSize += elementWriter.getSerializedSize(values.get(index));
        }
        output.writeUInt32NoTag(dataSize);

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

        int dataSize = 0;
        for (int index = 0; index < values.size(); index++) {
            dataSize += elementWriter.getSerializedSize(values.get(index));
        }
        return tagSize + CodedOutputStream.computeUInt32SizeNoTag(dataSize) + dataSize;
    }
}
