package com.gerardnantel.grpc.field.serializer;

import com.gerardnantel.grpc.field.writer.IFieldWriter;
import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.WireFormat;
import java.io.IOException;
import java.util.Map;

/**
 * Serializes Java maps as repeated protobuf map entries.
 */
public class MapFieldSerializer<KeyType, ValueType> implements IFieldSerializer {
    private final FieldValueReader<Map<KeyType, ValueType>> fieldReader;
    private final int fieldNumber;
    private final int keyFieldTag;
    private final int valueFieldTag;
    private final IFieldWriter<KeyType> keyFieldWriter;
    private final IFieldWriter<ValueType> valueFieldWriter;

    private final int tagSize;
    private final int baseMapEntrySize;

    MapFieldSerializer(
            FieldValueReader<Map<KeyType, ValueType>> fieldReader,
            int fieldNumber,
            int keyFieldTag,
            int valueFieldTag,
            IFieldWriter<KeyType> keyFieldWriter,
            IFieldWriter<ValueType> valueFieldWriter
    ) {
        this.fieldReader = fieldReader;
        this.fieldNumber = fieldNumber;
        this.keyFieldTag = keyFieldTag;
        this.valueFieldTag = valueFieldTag;
        this.keyFieldWriter = keyFieldWriter;
        this.valueFieldWriter = valueFieldWriter;

        tagSize = CodedOutputStream.computeTagSize(fieldNumber);
        baseMapEntrySize = CodedOutputStream.computeTagSize(1)
                + CodedOutputStream.computeTagSize(2);
    }

    @Override
    public <MessageType> void serialize(MessageType message, CodedOutputStream output) throws IOException {
        Map<KeyType, ValueType> map = fieldReader.read(message);
        if (map == null) {
            return;
        }

        for (Map.Entry<KeyType, ValueType> entry : map.entrySet()) {
            output.writeTag(fieldNumber, WireFormat.WIRETYPE_LENGTH_DELIMITED);

            int keySize = keyFieldWriter.getSerializedSize(entry.getKey());
            int valueSize = valueFieldWriter.getSerializedSize(entry.getValue());
            int serializedSize = baseMapEntrySize + keySize + valueSize;
            output.writeUInt32NoTag(serializedSize);

            output.writeUInt32NoTag(keyFieldTag);
            keyFieldWriter.write(entry.getKey(), output);

            output.writeUInt32NoTag(valueFieldTag);
            valueFieldWriter.write(entry.getValue(), output);
        }
    }

    @Override
    public <MessageType> int getSerializedSize(MessageType message) {
        Map<KeyType, ValueType> map = fieldReader.read(message);
        if (map == null
                || map.isEmpty()) {
            return 0;
        }

        // Size of all tags
        int serializedSize = (tagSize
                + baseMapEntrySize)
                * map.size();

        for (Map.Entry<KeyType, ValueType> entry : map.entrySet()) {
            int entrySize = keyFieldWriter.getSerializedSize(entry.getKey());
            entrySize += valueFieldWriter.getSerializedSize(entry.getValue());
            serializedSize += entrySize;
            // Size of encoded entry length
            serializedSize += CodedOutputStream.computeUInt32SizeNoTag(
                    baseMapEntrySize
                            + entrySize
            );
        }

        return serializedSize;
    }
}
