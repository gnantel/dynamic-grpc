package com.gerardnantel.grpc.spring;

import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.IGrpcClient;
import com.gerardnantel.grpc.service.RpcServiceFactory;
import io.grpc.BindableService;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.aop.TargetSource;
import org.springframework.aop.framework.Advised;
import org.springframework.context.ApplicationContext;
import org.springframework.core.DecoratingProxy;
import org.springframework.grpc.server.service.DefaultGrpcServiceDiscoverer;
import org.springframework.grpc.server.service.GrpcServiceSpec;

/**
 * Combines ordinary Spring gRPC BindableService beans with POJO services annotated by dynamic-grpc's {@link GrpcService}.
 *
 * Spring Boot checks for a bindable service before dynamic POJOs can be mapped. This discoverer filters the internal activation placeholder
 * while retaining starter-provided services such as reflection and health.
 */
class DynamicGrpcServiceDiscoverer implements org.springframework.grpc.server.service.GrpcServiceDiscoverer {
    private final ApplicationContext applicationContext;
    private final RpcServiceFactory serviceFactory;
    private final DefaultGrpcServiceDiscoverer defaultDiscoverer;
    private List<GrpcServiceSpec> services;

    DynamicGrpcServiceDiscoverer(ApplicationContext applicationContext, RpcServiceFactory serviceFactory) {
        this.applicationContext = applicationContext;
        this.serviceFactory = serviceFactory;
        defaultDiscoverer = new DefaultGrpcServiceDiscoverer(applicationContext);
    }

    @Override
    public synchronized List<GrpcServiceSpec> findServices() {
        if (services == null) {
            services = discoverServices();
        }
        return services;
    }

    private List<GrpcServiceSpec> discoverServices() {
        return Stream.concat(discoverBindableServices(), discoverAnnotatedDynamicServices()).toList();
    }

    private Stream<GrpcServiceSpec> discoverBindableServices() {
        return defaultDiscoverer.findServices()
                .stream()
                .filter(DynamicGrpcServiceDiscoverer::isNotActivationService);
    }

    private static boolean isNotActivationService(GrpcServiceSpec serviceSpec) {
        return !(serviceSpec.service() instanceof GrpcServerAutoConfigurationActivationService);
    }

    private Stream<GrpcServiceSpec> discoverAnnotatedDynamicServices() {
        return applicationContext.getBeansWithAnnotation(GrpcService.class)
                .values()
                .stream()
                .filter(DynamicGrpcServiceDiscoverer::isNotBindableService)
                .filter(DynamicGrpcServiceDiscoverer::isNotClient)
                .map(this::createServiceSpec);
    }

    private static boolean isNotBindableService(Object service) {
        return !(service instanceof BindableService);
    }

    private static boolean isNotClient(Object service) {
        return !isClient(service);
    }

    private static boolean isClient(Object service) {
        if (service instanceof IGrpcClient || decoratesClient(service)) {
            return true;
        }
        return service instanceof Advised proxy && hasClientTarget(proxy.getTargetSource());
    }

    private static boolean decoratesClient(Object service) {
        return service instanceof DecoratingProxy proxy && IGrpcClient.class.isAssignableFrom(proxy.getDecoratedClass());
    }

    private static boolean hasClientTarget(TargetSource source) {
        try {
            return isTargetClient(source);
        } catch (Exception failure) {
            throw new IllegalStateException("Cannot determine whether the gRPC bean is a client", failure);
        }
    }

    private static boolean isTargetClient(TargetSource source) throws Exception {
        Object target = source.getTarget();
        if (target == null) {
            return false;
        }
        try {
            return isClient(target);
        } finally {
            source.releaseTarget(target);
        }
    }

    private GrpcServiceSpec createServiceSpec(Object service) {
        return new GrpcServiceSpec(new SpringRpcService(serviceFactory.create(service)), null);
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
