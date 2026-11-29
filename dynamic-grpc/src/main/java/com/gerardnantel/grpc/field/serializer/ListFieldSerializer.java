package com.gerardnantel.grpc.field.serializer;

import com.gerardnantel.grpc.field.writer.IFieldWriter;
import com.gerardnantel.grpc.utils.ReflectionUtils;
import com.google.protobuf.CodedOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.List;

/** Serializes repeated protobuf fields from Java lists. */
public class ListFieldSerializer<ElementType> implements IFieldSerializer {
    private final Field field;
    private final int tag;
    private final IFieldWriter<ElementType> elementWriter;
    private final int tagSize;

    ListFieldSerializer(Field field, int tag, IFieldWriter<ElementType> elementWriter) {
        this.field = field;
        this.tag = tag;
        this.elementWriter = elementWriter;
        tagSize = CodedOutputStream.computeTagSize(tag);
    }

    @Override
    public <MessageType> void serialize(MessageType message, CodedOutputStream output) throws IOException {
        List<ElementType> list = ReflectionUtils.getField(message, field);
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
        List<ElementType> list = ReflectionUtils.getField(message, field);
        if (list == null) {
            return 0;
        }

        int serializedSize = tagSize * list.size();
        for (ElementType element : list) {
            serializedSize += elementWriter.getSerializedSize(element);
        }
        return serializedSize;
    }
}
