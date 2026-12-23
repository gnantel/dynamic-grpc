package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.GrpcService;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;

/**
 * Describes an annotated Java gRPC service and its methods.
 */
public class ServiceMetadata {
    private final Class<?> type;
    private final boolean client;
    private final String name;
    private final List<MethodMetadata> methods = new ArrayList<>();

    ServiceMetadata(Class<?> type) {
        this(type, false, getAnnotation(type).name());
    }

    private ServiceMetadata(Class<?> type, boolean client, String configuredName) {
        this.type = type;
        this.client = client;
        name = StringUtils.defaultIfBlank(configuredName, StringUtils.capitalize(type.getName()));
    }

    private static GrpcService getAnnotation(Class<?> serviceType) {
        GrpcService annotation = serviceType.getAnnotation(GrpcService.class);
        if (annotation == null) {
            throw new IllegalArgumentException("Service class has no GrpcService annotation");
        }
        return annotation;
    }

    static ServiceMetadata forClient(Class<?> type, String configuredName) {
        return new ServiceMetadata(type, true, configuredName);
    }

    boolean isClient() {
        return client;
    }

    boolean isServer() {
        return !isClient();
    }

    void addMethod(MethodMetadata method) {
        methods.add(method);
    }

    public Class<?> getType() {
        return type;
    }

    String getName() {
        return name;
    }

    public List<MethodMetadata> getMethods() {
        return methods;
    }

    Map<String, List<MethodMetadata>> methodsByRpcName() {
        return methods.stream().collect(Collectors.groupingBy(MethodMetadata::getRpcName, LinkedHashMap::new, Collectors.toList()));
    }
}
