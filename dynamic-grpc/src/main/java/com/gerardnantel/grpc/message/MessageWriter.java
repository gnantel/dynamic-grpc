package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.serializer.AnyFieldSerializer;
import com.gerardnantel.grpc.field.serializer.IFieldSerializer;
import com.gerardnantel.grpc.utils.IIntegerKeyedCollection;
import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.UnknownFieldSet;
import java.io.IOException;
import java.util.function.Function;

/**
 * Serializes mapped Java messages to protobuf output.
 */
public class MessageWriter<MessageType> {
    private final IIntegerKeyedCollection<IFieldSerializer> fieldSerializers;
    private final Function<Object, UnknownFieldSet> readUnknownFields;

    MessageWriter(IIntegerKeyedCollection<IFieldSerializer> fieldSerializers, Function<Object, UnknownFieldSet> readUnknownFields) {
        this.fieldSerializers = fieldSerializers;
        this.readUnknownFields = readUnknownFields;
    }

    public void write(MessageType message, CodedOutputStream output) throws IOException {
        for (IFieldSerializer fieldSerializer : fieldSerializers) {
            fieldSerializer.serialize(message, output);
        }
        readUnknownFields.apply(message).writeTo(output);
    }

    public int getSerializedSize(MessageType message) {
        int size = readUnknownFields.apply(message).getSerializedSize();
        for (IFieldSerializer fieldSerializer : fieldSerializers) {
            size += fieldSerializer.getSerializedSize(message);
        }
        return size;
    }

    void addFieldSerializer(FieldMetadata fieldMetadata, IFieldSerializer fieldSerializer) {
        IFieldSerializer existingFieldSerializer = fieldSerializers.get(fieldMetadata.getFieldNumber());
        if (existingFieldSerializer != null) {
            if (!(existingFieldSerializer instanceof AnyFieldSerializer)) {
                throw new IllegalStateException(
                        "More than one Java field is annotated with the same field number and not annotated with @Any"
                );
            }
            ((AnyFieldSerializer) existingFieldSerializer).addFieldSerializer(fieldMetadata.getTypeUrl(), fieldSerializer);
        } else {
            fieldSerializers.add(fieldMetadata.getFieldNumber(), fieldSerializer);
        }
    }
}
