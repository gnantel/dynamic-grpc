package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.FieldMetadataFactory;
import com.gerardnantel.grpc.field.ProtoBufType;
import com.gerardnantel.grpc.field.RepeatedElementPolicy;
import com.gerardnantel.grpc.service.MethodMetadata;
import com.gerardnantel.grpc.service.ServiceMetadata;
import com.gerardnantel.grpc.utils.ReflectionUtils;
import com.gerardnantel.grpc.utils.TypeUtils;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import org.apache.commons.lang3.StringUtils;

/**
 * Discovers metadata for message types reachable from a gRPC service.
 */
public class MessageMetadataDiscoverer {
    @SuppressWarnings("SpellCheckingInspection")
    private static final String TYPE_URL_PREFIX = "type.googleapis.com/";

    private final MessageMetadataRegistry registry;
    private final FieldMetadataFactory fieldMetadataFactory;

    private final Set<MessageMetadata> messagesToProcess = new LinkedHashSet<>();
    private final Set<Type> newMessageTypes = new LinkedHashSet<>();

    public MessageMetadataDiscoverer(
            MessageMetadataRegistry registry,
            FieldMetadataFactory fieldMetadataFactory,
            ServiceMetadata serviceMetadata
    ) {
        this.registry = registry;
        this.fieldMetadataFactory = fieldMetadataFactory;

        for (MethodMetadata methodMetadata : serviceMetadata.getMethods()) {
            addMessageTypeToProcess(methodMetadata.getRequestType());
            addMessageTypeToProcess(methodMetadata.getResponseType());
        }
    }

    private void addMessageTypeToProcess(Type resolvedType) {
        addMessageTypeToProcess(TypeUtils.getRawType(resolvedType), resolvedType);
    }

    private void addMessageTypeToProcess(Class<?> rawType, Type resolvedType) {
        if (!registry.containsForType(resolvedType)) {
            messagesToProcess.add(new MessageMetadata(rawType, resolvedType, getTypeUrl(rawType)));
            newMessageTypes.add(resolvedType);
        }
    }

    private String getTypeUrl(Class<?> rawType) {
        String typeUrl = getTypeUrlPossiblyWithoutPrefix(rawType);
        if (typeUrl.startsWith(TYPE_URL_PREFIX)) {
            return typeUrl;
        }
        return TYPE_URL_PREFIX + typeUrl;
    }

    private String getTypeUrlPossiblyWithoutPrefix(Class<?> rawType) {
        ProtoMessage messageAnnotation = rawType.getAnnotation(ProtoMessage.class);
        if ((messageAnnotation != null) && StringUtils.isNotEmpty(messageAnnotation.url())) {
            return messageAnnotation.url();
        }
        return rawType.getName();
    }

    public Set<Type> discoverMessages() {
        while (!messagesToProcess.isEmpty()) {
            discoverMessages(getNextMessageToProcess());
        }
        return newMessageTypes;
    }

    private MessageMetadata getNextMessageToProcess() {
        Iterator<MessageMetadata> iterator = messagesToProcess.iterator();
        MessageMetadata messageMetadata = iterator.next();
        iterator.remove();
        return messageMetadata;
    }

    private void discoverMessages(MessageMetadata messageMetadata) {
        registry.register(messageMetadata);

        Map<Field, ProtoField> annotationsByField = ReflectionUtils
                .getDeclaredFieldsWithAnnotation(messageMetadata.getRawType(), ProtoField.class);
        for (Map.Entry<Field, ProtoField> entry : annotationsByField.entrySet()) {
            FieldMetadata fieldMetadata = fieldMetadataFactory.create(entry.getKey(), entry.getValue(), messageMetadata);
            messageMetadata.addField(fieldMetadata);
        }

        discoverAdditionalMessagesFromFields(messageMetadata);
    }

    private void discoverAdditionalMessagesFromFields(MessageMetadata messageMetadata) {
        for (FieldMetadata field : messageMetadata.getFields()) {
            if (isDiscoverableMessage(field)) {
                addMessageTypeToProcess(field);
            }
        }
    }

    private static boolean isDiscoverableMessage(FieldMetadata field) {
        return field.getProtoBufType() == ProtoBufType.Message
                && !RepeatedElementPolicy.isUnsupportedNestedSetElement(field);
    }

    private void addMessageTypeToProcess(FieldMetadata field) {
        addMessageTypeToProcess(field.getEffectiveRawType(), field.getEffectiveResolvedType());
    }
}
