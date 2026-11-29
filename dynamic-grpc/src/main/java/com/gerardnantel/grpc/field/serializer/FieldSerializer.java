package com.gerardnantel.grpc.field.serializer;

import com.gerardnantel.grpc.field.writer.IFieldWriter;
import com.gerardnantel.grpc.utils.ReflectionUtils;
import com.google.protobuf.CodedOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Objects;

/** Serializes a reflected Java field with its protobuf tag. */
public class FieldSerializer<FieldType> implements IFieldSerializer {
    private final Field field;
    private final int tag;
    private final IFieldWriter<FieldType> writer;

    private final FieldType defaultValue;
    private final int tagSize;

    FieldSerializer(Field field, int tag, IFieldWriter<FieldType> writer) {
        this.field = field;
        this.tag = tag;
        this.writer = writer;

        this.defaultValue = writer.getDefaultValue();
        this.tagSize = CodedOutputStream.computeUInt32SizeNoTag(tag);
    }

    @Override
    public <MessageType> void serialize(MessageType message, CodedOutputStream output) throws IOException {
        FieldType value = ReflectionUtils.getField(message, field);
        if (isNotDefaultValue(value)) {
            output.writeUInt32NoTag(tag);
            writer.write(value, output);
        }
    }

    @Override
    public <MessageType> int getSerializedSize(MessageType message) {
        FieldType value = ReflectionUtils.getField(message, field);
        if (isDefaultValue(value)) {
            return 0;
        }

        return tagSize + writer.getSerializedSize(value);
    }

    private boolean isDefaultValue(FieldType value) {
        return value == null || Objects.equals(value, defaultValue);
    }

    private boolean isNotDefaultValue(FieldType value) {
        return !isDefaultValue(value);
    }
}
