package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.serializer.IFieldSerializer;
import com.gerardnantel.grpc.utils.IntegerKeyedCollectionFactory;
import java.util.Optional;

/**
 * Creates writers for mapped Java message types.
 */
public class MessageWriterFactory {
    <MessageType> MessageWriter<MessageType> create(MessageMetadata messageMetadata, Optional<IFieldSerializer> unknownFieldSerializer) {
        return new MessageWriter<>(
                IntegerKeyedCollectionFactory.create(messageMetadata.getFields(), FieldMetadata::getFieldNumber),
                unknownFieldSerializer
        );
    }
}
