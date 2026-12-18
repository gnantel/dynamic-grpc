package com.gerardnantel.grpc.field.serializer;

import com.gerardnantel.grpc.field.writer.IFieldWriter;
import com.google.protobuf.CodedOutputStream;
import java.io.IOException;
import java.util.Objects;

/**
 * Serializes a reflected Java field with its protobuf tag.
 */
class FieldSerializer<FieldType> implements IFieldSerializer {
    private final FieldValueReader<FieldType> fieldReader;
    private final int tag;
    private final IFieldWriter<FieldType> writer;

    private final FieldType defaultValue;
    private final int tagSize;

    FieldSerializer(
            FieldValueReader<FieldType> fieldReader,
            int tag,
            IFieldWriter<FieldType> writer,
            FieldType defaultValue
    ) {
        this.fieldReader = fieldReader;
        this.tag = tag;
        this.writer = writer;
        this.defaultValue = defaultValue;

        this.tagSize = CodedOutputStream.computeUInt32SizeNoTag(tag);
    }

    @Override
    public <MessageType> void serialize(MessageType message, CodedOutputStream output) throws IOException {
        FieldType value = fieldReader.read(message);
        if (isNotDefaultValue(value)) {
            output.writeUInt32NoTag(tag);
            writer.write(value, output);
        }
    }

    private boolean isNotDefaultValue(FieldType value) {
        return !isDefaultValue(value);
    }

    private boolean isDefaultValue(FieldType value) {
        return value == null || Objects.equals(value, defaultValue);
    }

    @Override
    public <MessageType> int getSerializedSize(MessageType message) {
        FieldType value = fieldReader.read(message);
        if (isDefaultValue(value)) {
            return 0;
        }

        return tagSize + writer.getSerializedSize(value);
    }
}
