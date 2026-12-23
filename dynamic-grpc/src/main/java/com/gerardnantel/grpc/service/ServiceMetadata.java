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
    private final String name;
    private final List<MethodMetadata> methods = new ArrayList<>();

    ServiceMetadata(Class<?> type) {
        this.type = type;

        GrpcService annotation = getAnnotation(type);
        name = determineServiceName(type, annotation);
    }

    private static GrpcService getAnnotation(Class<?> serviceType) {
        GrpcService annotation = serviceType.getAnnotation(GrpcService.class);
        if (annotation == null) {
            throw new IllegalArgumentException("Service class has no GrpcService annotation");
        }
        return annotation;
    }

    private static String determineServiceName(Class<?> serviceType, GrpcService annotation) {
        if (StringUtils.isNotBlank(annotation.name())) {
            return annotation.name();
        }
        return StringUtils.capitalize(serviceType.getName());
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
