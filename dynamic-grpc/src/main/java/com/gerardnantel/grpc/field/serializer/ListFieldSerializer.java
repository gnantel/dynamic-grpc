package com.gerardnantel.grpc.field.serializer;

import com.gerardnantel.grpc.field.writer.IFieldWriter;
import com.google.protobuf.CodedOutputStream;
import java.io.IOException;
import java.util.List;

/**
 * Serializes repeated protobuf fields from Java lists.
 */
public class ListFieldSerializer<ElementType> implements IFieldSerializer {
    private final FieldValueReader<List<ElementType>> fieldReader;
    private final int tag;
    private final IFieldWriter<ElementType> elementWriter;
    private final int tagSize;

    ListFieldSerializer(FieldValueReader<List<ElementType>> fieldReader, int tag, IFieldWriter<ElementType> elementWriter) {
        this.fieldReader = fieldReader;
        this.tag = tag;
        this.elementWriter = elementWriter;
        tagSize = CodedOutputStream.computeTagSize(tag);
    }

    @Override
    public <MessageType> void serialize(MessageType message, CodedOutputStream output) throws IOException {
        List<ElementType> list = fieldReader.read(message);
        if (list == null) {
            return;
        }

        for (ElementType element : list) {
            output.writeUInt32NoTag(tag);
            elementWriter.write(element, output);
        }
    }

    @Override
    public <MessageType> int getSerializedSize(MessageType message) {
        List<ElementType> list = fieldReader.read(message);
        if (list == null) {
            return 0;
        }

        int serializedSize = tagSize
                * list.size();
        for (ElementType element : list) {
            serializedSize += elementWriter.getSerializedSize(element);
        }
        return serializedSize;
    }
}
