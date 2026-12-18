package com.gerardnantel.grpc.field.serializer;

import com.gerardnantel.grpc.field.writer.IFieldWriter;
import com.google.protobuf.CodedOutputStream;
import java.io.IOException;
import java.util.Objects;

/**
 * Serializes a field value without writing its protobuf tag.
 */
class UntaggedFieldSerializer<FieldType> implements IFieldSerializer {
    private final FieldValueReader<FieldType> fieldReader;
    private final IFieldWriter<FieldType> writer;
    private final FieldType defaultValue;

    UntaggedFieldSerializer(
            FieldValueReader<FieldType> fieldReader,
            IFieldWriter<FieldType> writer,
            FieldType defaultValue
    ) {
        this.fieldReader = fieldReader;
        this.writer = writer;
        this.defaultValue = defaultValue;
    }

    @Override
    public <MessageType> void serialize(MessageType message, CodedOutputStream output) throws IOException {
        FieldType value = fieldReader.read(message);
        if (isNotDefaultValue(value)) {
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

        return writer.getSerializedSize(value);
    }
}
