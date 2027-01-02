package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.RepeatedFieldValidator;
import com.gerardnantel.grpc.service.ServiceMetadata;
import java.lang.reflect.Type;
import java.util.Set;

/**
 * Keeps newly discovered messages private to one service binding until their mappings are valid. A failed binding must not leave a
 * partially registered parser or writer in the shared mapper.
 */
public final class MessageDiscoverySession {
    private final MessageMetadataRegistry sharedMetadataRegistry;
    private final MessageParserRegistryPopulator parserRegistryPopulator;
    private final MessageWriterRegistryPopulator writerRegistryPopulator;
    private final MessageMetadataRegistry discoveredMetadataRegistry;
    private final Set<Type> newMessageTypes;

    public MessageDiscoverySession(
            MessageMetadataRegistry sharedMetadataRegistry,
            MessageParserRegistryPopulator parserRegistryPopulator,
            MessageWriterRegistryPopulator writerRegistryPopulator,
            MessageFieldDiscovery fieldDiscovery,
            ServiceMetadata serviceMetadata
    ) {
        this.sharedMetadataRegistry = sharedMetadataRegistry;
        this.parserRegistryPopulator = parserRegistryPopulator;
        this.writerRegistryPopulator = writerRegistryPopulator;
        discoveredMetadataRegistry = sharedMetadataRegistry.copyForValidation();
        newMessageTypes = new MessageMetadataDiscoverer(
                discoveredMetadataRegistry,
                fieldDiscovery,
                serviceMetadata
        ).discoverMessages();
    }

    public MessageMetadataRegistry discoveredMetadataRegistry() {
        return discoveredMetadataRegistry;
    }

    public void validateRepeatedFields() {
        for (Type type : newMessageTypes) {
            MessageMetadata message = discoveredMetadataRegistry.getForType(type);
            message.getFields()
                    .forEach(field -> RepeatedFieldValidator.validateWithoutSchema(field, message.resolveDeclaredFieldType(field)));
        }
    }

    public void validateServerRequests(ServiceMetadata service) {
        MessageGraph graph = new MessageGraph(discoveredMetadataRegistry);
        service.getMethods().forEach(method -> graph.visit(method.getRequestType(), DecodedMessageValidator::validate));
    }

    public void validateClientMessages(ServiceMetadata service) {
        new ClientMessageValidator(discoveredMetadataRegistry).validate(service);
    }

    public void commit() {
        bindExplicitConstructors();
        sharedMetadataRegistry.registerMessageTypesFrom(discoveredMetadataRegistry, newMessageTypes);
        parserRegistryPopulator.addMessageTypes(newMessageTypes);
        writerRegistryPopulator.addMessageTypes(newMessageTypes);
    }

    private void bindExplicitConstructors() {
        for (Type type : newMessageTypes) {
            discoveredMetadataRegistry.getForType(type).bindExplicitConstructor();
        }
    }
}
