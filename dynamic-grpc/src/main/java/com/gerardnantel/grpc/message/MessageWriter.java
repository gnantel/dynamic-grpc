package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.serializer.AnyFieldSerializer;
import com.gerardnantel.grpc.field.serializer.IFieldSerializer;
import com.gerardnantel.grpc.utils.IIntegerKeyedCollection;
import com.google.common.collect.Iterables;
import com.google.protobuf.CodedOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Uses the same sequence of serializers for sizing and writing. Only numbered fields participate in lookup, since multiple Any alternatives
 * can share one protobuf field number.
 */
public class MessageWriter<MessageType> {
    private final IIntegerKeyedCollection<IFieldSerializer> numberedSerializers;
    private final Iterable<IFieldSerializer> fieldSerializers;

    MessageWriter(IIntegerKeyedCollection<IFieldSerializer> numberedSerializers, Optional<IFieldSerializer> unknownFieldSerializer) {
        this.numberedSerializers = numberedSerializers;
        fieldSerializers = unknownFieldSerializer
                .map(serializer -> Iterables.concat(numberedSerializers, List.of(serializer)))
                .orElse(numberedSerializers);
    }

    public void write(MessageType message, CodedOutputStream output) throws IOException {
        for (IFieldSerializer fieldSerializer : fieldSerializers) {
            fieldSerializer.serialize(message, output);
        }
    }

    public int getSerializedSize(MessageType message) {
        int size = 0;
        for (IFieldSerializer fieldSerializer : fieldSerializers) {
            size += fieldSerializer.getSerializedSize(message);
        }
        return size;
    }

    void addFieldSerializer(FieldMetadata fieldMetadata, IFieldSerializer fieldSerializer) {
        IFieldSerializer existingFieldSerializer = numberedSerializers.get(fieldMetadata.getFieldNumber());
        if (existingFieldSerializer != null) {
            if (!(existingFieldSerializer instanceof AnyFieldSerializer)) {
                throw new IllegalStateException(
                        "More than one Java field is annotated with the same field number and not annotated with @Any"
                );
            }
            ((AnyFieldSerializer) existingFieldSerializer).addFieldSerializer(fieldMetadata.getTypeUrl(), fieldSerializer);
        } else {
            numberedSerializers.add(fieldMetadata.getFieldNumber(), fieldSerializer);
        }
    }
}
