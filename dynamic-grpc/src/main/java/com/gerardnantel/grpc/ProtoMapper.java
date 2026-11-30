package com.gerardnantel.grpc;

import com.gerardnantel.grpc.field.FieldComponents;
import com.gerardnantel.grpc.field.FieldMetadataFactory;
import com.gerardnantel.grpc.field.parser.FieldParserFactory;
import com.gerardnantel.grpc.field.reader.FieldReaderFactory;
import com.gerardnantel.grpc.field.serializer.FieldSerializerFactory;
import com.gerardnantel.grpc.field.setter.FieldSetterFactory;
import com.gerardnantel.grpc.field.writer.FieldWriterFactory;
import com.gerardnantel.grpc.message.MessageComponents;
import com.gerardnantel.grpc.message.MessageMarshallerFactory;
import com.gerardnantel.grpc.message.MessageMetadataRegistry;
import com.gerardnantel.grpc.message.MessageParserFactory;
import com.gerardnantel.grpc.message.MessageParserRegistry;
import com.gerardnantel.grpc.message.MessageParserRegistryPopulator;
import com.gerardnantel.grpc.message.MessageWriterFactory;
import com.gerardnantel.grpc.message.MessageWriterRegistry;
import com.gerardnantel.grpc.message.MessageWriterRegistryPopulator;
import com.gerardnantel.grpc.service.RpcServiceFactory;
import com.gerardnantel.grpc.service.ServerServiceDefinitionFactory;
import com.gerardnantel.grpc.service.ServiceComponents;
import io.grpc.BindableService;

/**
 * Creates bindable gRPC services from annotated Java service objects.
 */
public final class ProtoMapper {
    private final RpcServiceFactory serviceFactory;

    public ProtoMapper() {
        serviceFactory = createServiceFactory();
    }

    private static RpcServiceFactory createServiceFactory() {
        FieldComponents fieldComponents = new FieldComponents();

        MessageComponents messageComponents = new MessageComponents();
        MessageParserRegistry messageParserRegistry = messageComponents.messageParserRegistry();
        MessageParserFactory messageParserFactory = messageComponents.messageParserFactory(messageParserRegistry);
        MessageWriterFactory messageWriterFactory = messageComponents.messageWriterFactory();
        MessageWriterRegistry messageWriterRegistry = messageComponents.messageWriterRegistry();
        MessageMetadataRegistry messageMetadataRegistry = messageComponents.messageMetadataRegistry();
        MessageMarshallerFactory messageMarshallerFactory = messageComponents.messageMarshallerFactory(
                messageParserRegistry,
                messageWriterRegistry
        );

        FieldMetadataFactory fieldMetadataFactory = fieldComponents.fieldMetadataFactory();
        FieldSetterFactory fieldSetterFactory = fieldComponents.fieldSetterFactory();
        FieldReaderFactory fieldReaderFactory = fieldComponents.fieldReaderFactory(messageParserRegistry);
        FieldParserFactory fieldParserFactory = fieldComponents.fieldParserFactory(fieldReaderFactory, fieldSetterFactory);
        FieldWriterFactory fieldWriterFactory = fieldComponents.fieldWriterFactory(messageWriterRegistry);
        FieldSerializerFactory fieldSerializerFactory = fieldComponents.fieldSerializerFactory(
                messageMetadataRegistry,
                fieldWriterFactory
        );

        MessageParserRegistryPopulator messageParserRegistryPopulator = messageComponents.messageParserRegistryPopulator(
                messageMetadataRegistry,
                messageParserFactory,
                messageParserRegistry,
                fieldParserFactory
        );
        MessageWriterRegistryPopulator messageWriterRegistryPopulator = messageComponents.messageWriterRegistryPopulator(
                messageMetadataRegistry,
                messageWriterFactory,
                messageWriterRegistry,
                fieldSerializerFactory
        );

        ServiceComponents serviceComponents = new ServiceComponents();
        ServerServiceDefinitionFactory serverServiceDefinitionFactory = serviceComponents.serverServiceDefinitionFactory(
                messageMarshallerFactory
        );
        return serviceComponents.serviceFactory(
                messageMetadataRegistry,
                fieldMetadataFactory,
                messageParserRegistryPopulator,
                messageWriterRegistryPopulator,
                serverServiceDefinitionFactory
        );
    }

    public <ServiceType> BindableService createBindableService(ServiceType service) {
        return serviceFactory.create(service);
    }
}
