package com.gerardnantel.grpc;

import com.gerardnantel.grpc.field.FieldConfiguration;
import com.gerardnantel.grpc.field.FieldMetadataFactory;
import com.gerardnantel.grpc.field.parser.FieldParserFactory;
import com.gerardnantel.grpc.field.reader.FieldReaderFactory;
import com.gerardnantel.grpc.field.serializer.FieldSerializerFactory;
import com.gerardnantel.grpc.field.setter.FieldSetterFactory;
import com.gerardnantel.grpc.field.writer.FieldWriterFactory;
import com.gerardnantel.grpc.message.MessageConfiguration;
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
import com.gerardnantel.grpc.service.ServiceConfiguration;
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
        FieldConfiguration fieldConfiguration = new FieldConfiguration();

        MessageConfiguration messageConfiguration = new MessageConfiguration();
        MessageParserRegistry messageParserRegistry = messageConfiguration.messageParserRegistry();
        MessageParserFactory messageParserFactory = messageConfiguration.messageParserFactory(messageParserRegistry);
        MessageWriterFactory messageWriterFactory = messageConfiguration.messageWriterFactory();
        MessageWriterRegistry messageWriterRegistry = messageConfiguration.messageWriterRegistry();
        MessageMetadataRegistry messageMetadataRegistry = messageConfiguration.messageMetadataRegistry();
        MessageMarshallerFactory messageMarshallerFactory = messageConfiguration.messageMarshallerFactory(
                messageParserRegistry,
                messageWriterRegistry
        );

        FieldMetadataFactory fieldMetadataFactory = fieldConfiguration.fieldMetadataFactory();
        FieldSetterFactory fieldSetterFactory = fieldConfiguration.fieldSetterFactory();
        FieldReaderFactory fieldReaderFactory = fieldConfiguration.fieldReaderFactory(messageParserRegistry);
        FieldParserFactory fieldParserFactory = fieldConfiguration.fieldParserFactory(fieldReaderFactory, fieldSetterFactory);
        FieldWriterFactory fieldWriterFactory = fieldConfiguration.fieldWriterFactory(messageWriterRegistry);
        FieldSerializerFactory fieldSerializerFactory = fieldConfiguration.fieldSerializerFactory(
                messageMetadataRegistry,
                fieldWriterFactory
        );

        MessageParserRegistryPopulator messageParserRegistryPopulator = messageConfiguration.messageParserRegistryPopulator(
                messageMetadataRegistry,
                messageParserFactory,
                messageParserRegistry,
                fieldParserFactory
        );
        MessageWriterRegistryPopulator messageWriterRegistryPopulator = messageConfiguration.messageWriterRegistryPopulator(
                messageMetadataRegistry,
                messageWriterFactory,
                messageWriterRegistry,
                fieldSerializerFactory
        );

        ServiceConfiguration serviceConfiguration = new ServiceConfiguration();
        ServerServiceDefinitionFactory serverServiceDefinitionFactory = serviceConfiguration.serverServiceDefinitionFactory(
                messageMarshallerFactory
        );
        return serviceConfiguration.serviceFactory(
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
