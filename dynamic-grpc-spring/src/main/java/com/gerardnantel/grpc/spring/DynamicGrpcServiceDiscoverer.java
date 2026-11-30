package com.gerardnantel.grpc.spring;

import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.service.RpcServiceFactory;
import io.grpc.BindableService;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.context.ApplicationContext;
import org.springframework.grpc.server.service.DefaultGrpcServiceDiscoverer;
import org.springframework.grpc.server.service.GrpcServiceSpec;

/**
 * Supplies dynamically mapped services through Spring gRPC's service-discovery extension.
 */
class DynamicGrpcServiceDiscoverer implements org.springframework.grpc.server.service.GrpcServiceDiscoverer {
    private final ApplicationContext applicationContext;
    private final DefaultGrpcServiceDiscoverer defaultDiscoverer;
    private final RpcServiceFactory serviceFactory;
    private List<GrpcServiceSpec> services;

    DynamicGrpcServiceDiscoverer(ApplicationContext applicationContext, RpcServiceFactory serviceFactory) {
        this.applicationContext = applicationContext;
        defaultDiscoverer = new DefaultGrpcServiceDiscoverer(applicationContext);
        this.serviceFactory = serviceFactory;
    }

    @Override
    public synchronized List<GrpcServiceSpec> findServices() {
        if (services == null) {
            services = discoverServices();
        }
        return services;
    }

    private List<GrpcServiceSpec> discoverServices() {
        return Stream.concat(discoverSpringServices(), discoverDynamicServices()).toList();
    }

    private Stream<GrpcServiceSpec> discoverSpringServices() {
        return defaultDiscoverer.findServices()
                .stream()
                .filter(this::isNotActivationService);
    }

    private Stream<GrpcServiceSpec> discoverDynamicServices() {
        return applicationContext.getBeansWithAnnotation(GrpcService.class)
                .values()
                .stream()
                .filter(this::isNotBindableService)
                .map(this::createServiceSpec);
    }

    private boolean isNotActivationService(GrpcServiceSpec serviceSpec) {
        return !(serviceSpec.service() instanceof GrpcServerActivationService);
    }

    private boolean isNotBindableService(Object service) {
        return !(service instanceof BindableService);
    }

    private GrpcServiceSpec createServiceSpec(Object service) {
        return new GrpcServiceSpec(new SpringRpcService(serviceFactory, service), null);
    }

    @Override
    public List<String> listServiceNames() {
        return findServices()
                .stream()
                .map(GrpcServiceSpec::service)
                .map(service -> service.bindService().getServiceDescriptor().getName())
                .toList();
    }
}
