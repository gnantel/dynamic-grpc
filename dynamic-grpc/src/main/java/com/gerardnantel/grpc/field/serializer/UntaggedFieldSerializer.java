package com.gerardnantel.grpc.field.serializer;

import com.gerardnantel.grpc.field.writer.IFieldWriter;
import com.gerardnantel.grpc.utils.ReflectionUtils;
import com.google.protobuf.CodedOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Objects;

/** Serializes a field value without writing its protobuf tag. */
public class UntaggedFieldSerializer<FieldType> implements IFieldSerializer {
    private final Field field;
    private final IFieldWriter<FieldType> writer;
    private final FieldType defaultValue;

    UntaggedFieldSerializer(Field field, IFieldWriter<FieldType> writer) {
        this.field = field;
        this.writer = writer;
        this.defaultValue = writer.getDefaultValue();
    }

    @Override
    public <MessageType> void serialize(MessageType message, CodedOutputStream output) throws IOException {
        FieldType value = ReflectionUtils.getField(message, field);
        if (isNotDefaultValue(value)) {
            writer.write(value, output);
        }
    }

    @Override
    public <MessageType> int getSerializedSize(MessageType message) {
        FieldType value = ReflectionUtils.getField(message, field);
        if (isDefaultValue(value)) {
            return 0;
        }

        return writer.getSerializedSize(value);
    }

    private boolean isDefaultValue(FieldType value) {
        return value == null || Objects.equals(value, defaultValue);
    }

    private boolean isNotDefaultValue(FieldType value) {
        return !isDefaultValue(value);
    }
}
