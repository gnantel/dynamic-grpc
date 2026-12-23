package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.serializer.FieldSerializerFactory;
import com.gerardnantel.grpc.utils.IntegerKeyedCollectionFactory;
import com.google.protobuf.UnknownFieldSet;
import java.util.function.Function;

/**
 * Creates writers for mapped Java message types.
 */
public class MessageWriterFactory {
    <MessageType> MessageWriter<MessageType> create(MessageMetadata messageMetadata) {
        Function<Object, UnknownFieldSet> readUnknownFields = messageMetadata.unknownFieldTarget()
                .map(FieldSerializerFactory::createUnknownFieldReader)
                .orElse(message -> UnknownFieldSet.getDefaultInstance());
        return new MessageWriter<>(
                IntegerKeyedCollectionFactory.create(messageMetadata.getFields(), FieldMetadata::getFieldNumber),
                readUnknownFields
        );
    }
}
