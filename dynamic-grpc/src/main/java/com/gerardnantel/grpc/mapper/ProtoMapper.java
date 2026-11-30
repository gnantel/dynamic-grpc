package com.gerardnantel.grpc.mapper;

import com.gerardnantel.grpc.field.FieldMetadataFactory;
import com.gerardnantel.grpc.field.parser.FieldParserFactory;
import com.gerardnantel.grpc.field.reader.FieldReaderFactory;
import com.gerardnantel.grpc.field.serializer.FieldSerializerFactory;
import com.gerardnantel.grpc.field.setter.FieldSetterFactory;
import com.gerardnantel.grpc.field.writer.FieldWriterFactory;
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
import com.google.protobuf.ExtensionRegistryLite;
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
        MessageParserRegistry messageParserRegistry = new MessageParserRegistry();
        MessageParserFactory messageParserFactory = new MessageParserFactory(messageParserRegistry);
        MessageWriterFactory messageWriterFactory = new MessageWriterFactory();
        MessageWriterRegistry messageWriterRegistry = new MessageWriterRegistry();
        MessageMetadataRegistry messageMetadataRegistry = new MessageMetadataRegistry();
        MessageMarshallerFactory messageMarshallerFactory = new MessageMarshallerFactory(
                messageParserRegistry,
                messageWriterRegistry
        );

        FieldMetadataFactory fieldMetadataFactory = new FieldMetadataFactory();
        FieldSetterFactory fieldSetterFactory = new FieldSetterFactory();
        FieldReaderFactory fieldReaderFactory = new FieldReaderFactory(
                messageParserRegistry,
                ExtensionRegistryLite.getEmptyRegistry()
        );
        FieldParserFactory fieldParserFactory = new FieldParserFactory(fieldReaderFactory, fieldSetterFactory);
        FieldWriterFactory fieldWriterFactory = new FieldWriterFactory(messageWriterRegistry);
        FieldSerializerFactory fieldSerializerFactory = new FieldSerializerFactory(
                messageMetadataRegistry,
                fieldWriterFactory
        );

        MessageParserRegistryPopulator messageParserRegistryPopulator = new MessageParserRegistryPopulator(
                messageMetadataRegistry,
                messageParserFactory,
                messageParserRegistry,
                fieldParserFactory
        );
        MessageWriterRegistryPopulator messageWriterRegistryPopulator = new MessageWriterRegistryPopulator(
                messageMetadataRegistry,
                messageWriterFactory,
                messageWriterRegistry,
                fieldSerializerFactory
        );

        ServerServiceDefinitionFactory serverServiceDefinitionFactory = new ServerServiceDefinitionFactory(
                messageMarshallerFactory
        );
        return new RpcServiceFactory(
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
