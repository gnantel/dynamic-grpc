package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.serializer.AnyFieldSerializer;
import com.gerardnantel.grpc.field.serializer.IFieldSerializer;
import com.gerardnantel.grpc.utils.IIntegerKeyedCollection;
import com.google.protobuf.CodedOutputStream;
import java.io.IOException;

/**
 * Serializes mapped Java messages to protobuf output.
 */
public class MessageWriter<MessageType> {
    private final IIntegerKeyedCollection<IFieldSerializer> fieldSerializers;
    private final UnknownFieldBinding unknownFieldBinding;

    MessageWriter(IIntegerKeyedCollection<IFieldSerializer> fieldSerializers, UnknownFieldBinding unknownFieldBinding) {
        this.fieldSerializers = fieldSerializers;
        this.unknownFieldBinding = unknownFieldBinding;
    }

    public void write(MessageType message, CodedOutputStream output) throws IOException {
        for (IFieldSerializer fieldSerializer : fieldSerializers) {
            fieldSerializer.serialize(message, output);
        }
        if (unknownFieldBinding != null) {
            unknownFieldBinding.read(message).writeTo(output);
        }
    }

    public int getSerializedSize(MessageType message) {
        int size = unknownFieldBinding == null ? 0 : unknownFieldBinding.read(message).getSerializedSize();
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
