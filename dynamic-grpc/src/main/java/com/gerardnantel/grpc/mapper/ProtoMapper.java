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
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.gerardnantel.grpc.service.RpcServiceFactory;
import com.gerardnantel.grpc.service.ServerServiceDefinitionFactory;
import com.gerardnantel.grpc.service.ServiceSchemaValidator;
import com.google.protobuf.ExtensionRegistryLite;
import io.grpc.BindableService;
import java.util.Objects;

/**
 * Maps annotated Java service objects to gRPC {@link BindableService} instances without generated server classes.
 *
 * <p>
 * Each service class uses {@code @GrpcService}; exposed methods use {@code @GrpcMethod}; and request, response, and nested message classes
 * use {@code @ProtoMessage} and {@code @ProtoField}. Creating a bindable service discovers that complete message graph and prepares parsers
 * and serializers for it.
 *
 * <p>
 * The mapper uses an empty protobuf extension registry. Applications normally create services during startup and register the returned
 * bindable services with their chosen gRPC server transport.
 */
public final class ProtoMapper {
    private final RpcServiceFactory serviceFactory;

    /**
     * Creates a mapper without protobuf schema validation.
     *
     * <p>
     * Parsing or serializing Java enum values requires {@link #ProtoMapper(ProtoSchema)} because enum wire numbers come from protobuf
     * descriptors rather than Java ordinals.
     */
    public ProtoMapper() {
        serviceFactory = createServiceFactory(null);
    }

    /**
     * Creates a mapper that validates every service and message mapping against a protobuf schema.
     *
     * @param schema
     *            protobuf schema used to validate services before they are exposed
     * @throws NullPointerException
     *             when {@code schema} is {@code null}
     */
    public ProtoMapper(ProtoSchema schema) {
        serviceFactory = createServiceFactory(Objects.requireNonNull(schema, "schema"));
    }

    private static RpcServiceFactory createServiceFactory(ProtoSchema schema) {
        MessageParserRegistry messageParserRegistry = new MessageParserRegistry();
        FieldSetterFactory fieldSetterFactory = new FieldSetterFactory();
        MessageParserFactory messageParserFactory = new MessageParserFactory(messageParserRegistry, fieldSetterFactory);
        MessageWriterFactory messageWriterFactory = new MessageWriterFactory();
        MessageWriterRegistry messageWriterRegistry = new MessageWriterRegistry();
        MessageMetadataRegistry messageMetadataRegistry = new MessageMetadataRegistry();
        MessageMarshallerFactory messageMarshallerFactory = new MessageMarshallerFactory(
                messageParserRegistry,
                messageWriterRegistry
        );

        FieldMetadataFactory fieldMetadataFactory = new FieldMetadataFactory();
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
                serverServiceDefinitionFactory,
                ServiceSchemaValidator.createForOptionalSchema(schema)
        );
    }

    /**
     * Creates a bindable gRPC service from an annotated Java service instance.
     *
     * @param service
     *            service instance whose class and RPC methods carry dynamic-grpc annotations
     * @param <ServiceType>
     *            Java service type
     * @return bindable service suitable for registration with a gRPC server
     * @throws NullPointerException
     *             when {@code service} is {@code null}
     * @throws IllegalArgumentException
     *             when service, method, or message annotations do not describe a supported mapping
     * @throws IllegalStateException
     *             when mapped message fields contain conflicting ordinary protobuf field numbers
     */
    public <ServiceType> BindableService createBindableService(ServiceType service) {
        return serviceFactory.create(service);
    }
}
