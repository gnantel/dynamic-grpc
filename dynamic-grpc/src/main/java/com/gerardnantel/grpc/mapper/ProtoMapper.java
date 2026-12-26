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
import com.gerardnantel.grpc.service.RpcClientFactory;
import com.gerardnantel.grpc.service.RpcContractFactory;
import com.gerardnantel.grpc.service.RpcServiceFactory;
import com.google.protobuf.ExtensionRegistryLite;
import io.grpc.BindableService;
import io.grpc.Channel;
import java.util.Objects;

/**
 * Maps annotated Java contracts to gRPC clients and {@link BindableService} instances without generated stubs.
 *
 * <p>
 * Each service class or shared interface uses {@code @GrpcService}; exposed methods use {@code @GrpcMethod}; and request, response, and
 * nested message classes use {@code @ProtoMessage}. Numbered fields require {@code @ProtoField} unless a supplied {@link ProtoSchema}
 * identifies them unambiguously by name. Creating a bindable service prepares parsers and serializers for the complete message graph.
 *
 * <p>
 * The mapper uses an empty protobuf extension registry. Applications normally create services during startup and register the returned
 * bindable services with their chosen gRPC server transport.
 */
public final class ProtoMapper {
    private final RpcServiceFactory serviceFactory;
    private final RpcClientFactory clientFactory;

    /**
     * Creates a mapper without protobuf schema validation.
     *
     * <p>
     * Parsing or serializing Java enum values requires {@link #ProtoMapper(ProtoSchema)} because enum wire numbers come from protobuf
     * descriptors rather than Java ordinals.
     */
    public ProtoMapper() {
        this(createContractFactory(null));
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
        this(createContractFactory(Objects.requireNonNull(schema, "schema")));
    }

    private ProtoMapper(RpcContractFactory contractFactory) {
        serviceFactory = new RpcServiceFactory(contractFactory);
        clientFactory = new RpcClientFactory(contractFactory);
    }

    private static RpcContractFactory createContractFactory(ProtoSchema schema) {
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

        return new RpcContractFactory(
                messageMetadataRegistry,
                messageParserRegistryPopulator,
                messageWriterRegistryPopulator,
                messageMarshallerFactory,
                fieldMetadataFactory,
                schema
        );
    }

    /**
     * Creates a bindable gRPC service from an annotated Java service instance.
     *
     * @param service
     *            instance of an annotated service class or implementation of a single annotated service interface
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

    /**
     * Binds a client interface without making a call. Independent {@code @GrpcClient} interfaces can mix observer methods, blocking unary
     * and server-streaming calls, and unary {@link java.util.concurrent.CompletableFuture} methods. Cancelling the returned future cancels
     * its RPC. Shared {@code @GrpcService} interfaces use observer signatures only. The caller owns the channel and its lifetime. A
     * supplied schema validates the declared RPCs without requiring the client to implement the entire service.
     *
     * @param contract
     *            an {@code @GrpcClient} or shared {@code @GrpcService} interface
     * @param channel
     *            channel used for each invocation
     * @param <Client>
     *            client interface type
     * @return a client that forwards annotated calls to the channel
     * @throws NullPointerException
     *             if either argument is null
     * @throws IllegalArgumentException
     *             if the contract or its RPCs are unsupported
     */
    public <Client> Client createClient(Class<Client> contract, Channel channel) {
        return clientFactory.create(Objects.requireNonNull(contract, "contract"), Objects.requireNonNull(channel, "channel"));
    }
}
