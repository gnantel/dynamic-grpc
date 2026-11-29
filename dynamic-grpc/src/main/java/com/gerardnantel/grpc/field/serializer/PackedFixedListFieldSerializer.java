package com.gerardnantel.grpc.field.serializer;

import com.gerardnantel.grpc.field.writer.IFieldWriter;
import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.WireFormat;
import java.io.IOException;
import java.util.List;

/**
 * Serializes fixed-width repeated values using packed protobuf encoding.
 */
public class PackedFixedListFieldSerializer<ElementType> implements IFieldSerializer {
    private final FieldValueReader<List<ElementType>> fieldReader;
    private final int fieldNumber;
    private final IFieldWriter<ElementType> elementWriter;

    private final int tagSize;
    private final int elementSize;

    PackedFixedListFieldSerializer(
            FieldValueReader<List<ElementType>> fieldReader,
            int fieldNumber,
            IFieldWriter<ElementType> elementWriter
    ) {
        this.fieldReader = fieldReader;
        this.fieldNumber = fieldNumber;
        this.elementWriter = elementWriter;

        tagSize = CodedOutputStream.computeTagSize(fieldNumber);
        elementSize = elementWriter.getSerializedSize(elementWriter.getDefaultValue());
    }

    @Override
    public <MessageType> void serialize(MessageType message, CodedOutputStream output) throws IOException {
        List<ElementType> list = fieldReader.read(message);
        if (list == null
                || list.isEmpty()) {
            return;
        }

        output.writeTag(fieldNumber, WireFormat.WIRETYPE_LENGTH_DELIMITED);
        output.writeUInt32NoTag(
                elementSize
                        * list.size()
        );
        for (ElementType element : list) {
            elementWriter.write(element, output);
        }
    }

    @Override
    public <MessageType> int getSerializedSize(MessageType message) {
        List<ElementType> list = fieldReader.read(message);
        if (list == null
                || list.isEmpty()) {
            return 0;
        }

        int dataSize = elementSize
                * list.size();
        return tagSize
                + CodedOutputStream.computeInt32SizeNoTag(dataSize)
                + dataSize;
    }
}
