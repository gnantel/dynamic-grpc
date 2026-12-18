package com.gerardnantel.grpc.field.serializer;

import com.gerardnantel.grpc.field.writer.IFieldWriter;
import com.google.protobuf.CodedOutputStream;
import java.io.IOException;
import java.util.Objects;

/**
 * Serializes a field according to configurable tag and default-value behavior.
 */
class ConfigurableFieldSerializer<FieldType> implements IFieldSerializer {
    private final FieldValueReader<FieldType> fieldReader;
    private final int tag;
    private final IFieldWriter<FieldType> writer;
    private final FieldType defaultValue;
    private final boolean writeDefaults;
    private final boolean writeTags;

    private int tagSize;

    ConfigurableFieldSerializer(
            FieldValueReader<FieldType> fieldReader,
            int tag,
            IFieldWriter<FieldType> writer,
            FieldType defaultValue,
            boolean writeDefaults,
            boolean writeTags
    ) {
        this.fieldReader = fieldReader;
        this.tag = tag;
        this.writer = writer;
        this.defaultValue = defaultValue;
        this.writeDefaults = writeDefaults;
        this.writeTags = writeTags;

        this.tagSize = CodedOutputStream.computeUInt32SizeNoTag(tag);
    }

    @Override
    public <MessageType> void serialize(MessageType message, CodedOutputStream output) throws IOException {
        FieldType value = fieldReader.read(message);
        if (shouldWriteValue(value)) {
            if (writeTags) {
                output.writeUInt32NoTag(tag);
            }
            writer.write(value, output);
        }
    }

    private boolean shouldWriteValue(FieldType value) {
        return value != null && (writeDefaults || isNotDefaultValue(value));
    }

    private boolean isNotDefaultValue(FieldType value) {
        return !Objects.equals(value, defaultValue);
    }

    @Override
    public <MessageType> int getSerializedSize(MessageType message) {
        FieldType value = fieldReader.read(message);
        if (shouldWriteValue(value)) {
            int serializedSize = writer.getSerializedSize(value);
            if (writeTags) {
                serializedSize += tagSize;
            }
            return serializedSize;
        }

        return 0;
    }
}
