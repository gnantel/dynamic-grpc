package com.gerardnantel.grpc.field.serializer;

import com.gerardnantel.grpc.field.writer.IFieldWriter;
import com.gerardnantel.grpc.utils.ReflectionUtils;
import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.WireFormat;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.List;

/** Serializes variable-width repeated values using packed protobuf encoding. */
public class PackedVariableListFieldSerializer<ElementType> implements IFieldSerializer {
    private final Field field;
    private final int fieldNumber;
    private final IFieldWriter<ElementType> elementWriter;

    private final int tagSize;

    PackedVariableListFieldSerializer(Field field, int fieldNumber, IFieldWriter<ElementType> elementWriter) {
        this.field = field;
        this.fieldNumber = fieldNumber;
        this.elementWriter = elementWriter;

        tagSize = CodedOutputStream.computeTagSize(fieldNumber);
    }

    @Override
    public <MessageType> void serialize(MessageType message, CodedOutputStream output) throws IOException {
        List<ElementType> list = ReflectionUtils.getField(message, field);
        if (list == null || list.isEmpty()) {
            return;
        }

        output.writeTag(fieldNumber, WireFormat.WIRETYPE_LENGTH_DELIMITED);

        // TODO: Remember data size from getSerializedSize()?
        // Can't memoize if instance used by more than one thread simultaneously
        int dataSize = 0;
        for (ElementType element : list) {
            dataSize += elementWriter.getSerializedSize(element);
        }
        output.writeUInt32NoTag(dataSize);

        for (ElementType element : list) {
            elementWriter.write(element, output);
        }
    }

    @Override
    public <MessageType> int getSerializedSize(MessageType message) {
        List<ElementType> list = ReflectionUtils.getField(message, field);
        if (list == null || list.isEmpty()) {
            return 0;
        }

        int dataSize = 0;
        for (ElementType element : list) {
            dataSize += elementWriter.getSerializedSize(element);
        }
        return tagSize + CodedOutputStream.computeUInt32SizeNoTag(dataSize) + dataSize;
    }
}
