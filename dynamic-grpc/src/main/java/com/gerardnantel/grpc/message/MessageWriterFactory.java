package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.utils.IntegerKeyedCollectionFactory;

/**
 * Creates writers for mapped Java message types.
 */
public class MessageWriterFactory {
    <MessageType> MessageWriter<MessageType> create(MessageMetadata messageMetadata) {
        return new MessageWriter<>(
                IntegerKeyedCollectionFactory.create(messageMetadata.getFields(), FieldMetadata::getFieldNumber),
                messageMetadata.unknownFieldBinding()
        );
    }
}
