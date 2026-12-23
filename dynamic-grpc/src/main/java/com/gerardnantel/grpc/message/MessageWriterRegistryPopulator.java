package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.serializer.FieldSerializerFactory;
import com.gerardnantel.grpc.field.serializer.IFieldSerializer;
import java.lang.reflect.Type;

/**
 * Creates and initializes writers for newly discovered message types.
 */
public class MessageWriterRegistryPopulator {
    private final MessageMetadataRegistry messageMetadataRegistry;
    private final MessageWriterFactory messageWriterFactory;
    private final MessageWriterRegistry messageWriterRegistry;
    private final FieldSerializerFactory fieldSerializerFactory;

    public MessageWriterRegistryPopulator(
            MessageMetadataRegistry messageMetadataRegistry,
            MessageWriterFactory messageWriterFactory,
            MessageWriterRegistry messageWriterRegistry,
            FieldSerializerFactory fieldSerializerFactory
    ) {
        this.messageMetadataRegistry = messageMetadataRegistry;
        this.messageWriterFactory = messageWriterFactory;
        this.messageWriterRegistry = messageWriterRegistry;
        this.fieldSerializerFactory = fieldSerializerFactory;
    }

    public void addMessageTypes(Iterable<Type> messageTypes) {
        createMessageWritersForNewMessageTypes(messageTypes);
        createFieldSerializersForNewMessageParsers(messageTypes);
    }

    private void createMessageWritersForNewMessageTypes(Iterable<Type> newMessageTypes) {
        for (Type messageType : newMessageTypes) {
            createAndRegisterMessageWriter(messageType);
        }
    }

    private <MessageType> void createAndRegisterMessageWriter(Type messageType) {
        MessageMetadata messageMetadata = messageMetadataRegistry.getForType(messageType);
        MessageWriter<MessageType> messageWriter = messageWriterFactory.create(
                messageMetadata,
                messageMetadata.unknownFieldTarget().map(fieldSerializerFactory::createUnknownFieldSerializer)
        );
        messageWriterRegistry.register(messageType, messageWriter);
    }

    private void createFieldSerializersForNewMessageParsers(Iterable<Type> newMessageTypes) {
        for (Type messageType : newMessageTypes) {
            createFieldSerializersForNewMessageParser(messageType);
        }
    }

    private <MessageType> void createFieldSerializersForNewMessageParser(Type messageType) {
        MessageMetadata messageMetadata = messageMetadataRegistry.getForType(messageType);
        MessageWriter<MessageType> messageWriter = messageWriterRegistry.getForType(messageType);
        for (FieldMetadata fieldMetadata : messageMetadata.getFields()) {
            messageWriter.addFieldSerializer(fieldMetadata, createFieldSerializer(fieldMetadata));
        }
    }

    private IFieldSerializer createFieldSerializer(FieldMetadata field) {
        return fieldSerializerFactory.create(field);
    }
}
