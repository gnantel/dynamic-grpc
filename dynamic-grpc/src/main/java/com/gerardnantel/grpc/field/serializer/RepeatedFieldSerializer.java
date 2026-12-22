package com.gerardnantel.grpc.field.serializer;

import com.gerardnantel.grpc.field.writer.IFieldWriter;
import com.gerardnantel.grpc.field.serializer.RepeatedFieldValueReader.IndexedRepeatedValues;
import com.google.protobuf.CodedOutputStream;
import java.io.IOException;

/**
 * Serializes unpacked repeated protobuf fields from Java lists or arrays.
 */
class RepeatedFieldSerializer<ElementType> implements IFieldSerializer {
    private final RepeatedFieldValueReader<ElementType> fieldReader;
    private final int tag;
    private final IFieldWriter<ElementType> elementWriter;
    private final int tagSize;

    RepeatedFieldSerializer(
            RepeatedFieldValueReader<ElementType> fieldReader,
            int tag,
            IFieldWriter<ElementType> elementWriter
    ) {
        this.fieldReader = fieldReader;
        this.tag = tag;
        this.elementWriter = elementWriter;
        tagSize = CodedOutputStream.computeUInt32SizeNoTag(tag);
    }

    @Override
    public <MessageType> void serialize(MessageType message, CodedOutputStream output) throws IOException {
        IndexedRepeatedValues<ElementType> values = fieldReader.read(message);
        if (values == null) {
            return;
        }

        for (int index = 0; index < values.size(); index++) {
            output.writeUInt32NoTag(tag);
            elementWriter.write(values.get(index), output);
        }
    }

    @Override
    public <MessageType> int getSerializedSize(MessageType message) {
        IndexedRepeatedValues<ElementType> values = fieldReader.read(message);
        if (values == null) {
            return 0;
        }

        int serializedSize = tagSize * values.size();
        for (int index = 0; index < values.size(); index++) {
            serializedSize += elementWriter.getSerializedSize(values.get(index));
        }
        return serializedSize;
    }
}
