package com.gerardnantel.grpc.field.serializer;

import com.gerardnantel.grpc.field.writer.IFieldWriter;
import com.gerardnantel.grpc.utils.ReflectionUtils;
import com.google.protobuf.CodedOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Objects;

/** Serializes a field according to configurable tag and default-value behavior. */
public class ConfigurableFieldSerializer<FieldType> implements IFieldSerializer {
    private final Field field;
    private final int tag;
    private final IFieldWriter<FieldType> writer;
    private final boolean writeDefaults;
    private final boolean writeTags;

    private final FieldType defaultValue;
    private int tagSize;

    ConfigurableFieldSerializer(
            Field field, int tag, IFieldWriter<FieldType> writer, boolean writeDefaults, boolean writeTags) {
        this.field = field;
        this.tag = tag;
        this.writer = writer;
        this.writeDefaults = writeDefaults;
        this.writeTags = writeTags;

        this.defaultValue = writer.getDefaultValue();
        this.tagSize = CodedOutputStream.computeUInt32SizeNoTag(tag);
    }

    @Override
    public <MessageType> void serialize(MessageType message, CodedOutputStream output) throws IOException {
        FieldType value = ReflectionUtils.getField(message, field);
        if (shouldWriteValue(value)) {
            if (writeTags) {
                output.writeUInt32NoTag(tag);
            }
            writer.write(value, output);
        }
    }

    @Override
    public <MessageType> int getSerializedSize(MessageType message) {
        FieldType value = ReflectionUtils.getField(message, field);
        if (shouldWriteValue(value)) {
            int serializedSize = writer.getSerializedSize(value);
            if (writeTags) {
                serializedSize += tagSize;
            }
            return serializedSize;
        }

        return 0;
    }

    private boolean shouldWriteValue(FieldType value) {
        return value != null && (writeDefaults || isNotDefaultValue(value));
    }

    private boolean isNotDefaultValue(FieldType value) {
        return !Objects.equals(value, defaultValue);
    }
}
