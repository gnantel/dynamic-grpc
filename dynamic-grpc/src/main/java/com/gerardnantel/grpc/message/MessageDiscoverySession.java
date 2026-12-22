package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.FieldMetadataFactory;
import com.gerardnantel.grpc.service.ServiceMetadata;
import java.lang.reflect.Type;
import java.util.Set;

/**
 * Isolates message discovery until schema validation succeeds.
 */
public final class MessageDiscoverySession {
    private final MessageMetadataRegistry sharedMetadataRegistry;
    private final MessageMetadataRegistry discoveredMetadataRegistry;
    private final MessageParserRegistryPopulator parserRegistryPopulator;
    private final MessageWriterRegistryPopulator writerRegistryPopulator;
    private final Set<Type> newMessageTypes;

    public MessageDiscoverySession(
            MessageMetadataRegistry sharedMetadataRegistry,
            FieldMetadataFactory fieldMetadataFactory,
            MessageParserRegistryPopulator parserRegistryPopulator,
            MessageWriterRegistryPopulator writerRegistryPopulator,
            ServiceMetadata serviceMetadata
    ) {
        this.sharedMetadataRegistry = sharedMetadataRegistry;
        this.parserRegistryPopulator = parserRegistryPopulator;
        this.writerRegistryPopulator = writerRegistryPopulator;
        discoveredMetadataRegistry = sharedMetadataRegistry.copyForValidation();
        newMessageTypes = new MessageMetadataDiscoverer(
                discoveredMetadataRegistry,
                fieldMetadataFactory,
                serviceMetadata
        ).discoverMessages();
    }

    public MessageMetadataRegistry discoveredMetadataRegistry() {
        return discoveredMetadataRegistry;
    }

    public void validateParserStorage() {
        new RepeatedCollectionParserStorageValidator(discoveredMetadataRegistry).validate(newMessageTypes);
    }

    public void commit() {
        sharedMetadataRegistry.registerMessageTypesFrom(discoveredMetadataRegistry, newMessageTypes);
        parserRegistryPopulator.addMessageTypes(newMessageTypes);
        writerRegistryPopulator.addMessageTypes(newMessageTypes);
    }
}
