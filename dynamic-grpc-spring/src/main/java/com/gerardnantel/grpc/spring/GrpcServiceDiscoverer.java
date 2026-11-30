package com.gerardnantel.grpc.spring;

import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.service.RpcServiceFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.lang.NonNull;

/**
 * Discovers beans annotated with {@link GrpcService} and creates corresponding dynamic gRPC services for each.
 *
 * Implemented as a {@link BeanFactoryPostProcessor} to support the legacy gRPC Spring Boot starter. Its service discovery runs before
 * ordinary application beans are instantiated, so the dynamic bindable services must be registered during bean-factory post-processing.
 *
 * Each registration is a {@link FactoryBean} that defers access to the annotated application bean until the starter requests the bindable
 * service. This preserves Spring's normal bean lifecycle while ensuring the starter can discover every dynamically mapped service.
 */
class GrpcServiceDiscoverer implements BeanFactoryPostProcessor {
    private final RpcServiceFactory serviceFactory;

    GrpcServiceDiscoverer(RpcServiceFactory serviceFactory) {
        this.serviceFactory = serviceFactory;
    }

    @Override
    public void postProcessBeanFactory(@NonNull ConfigurableListableBeanFactory beanFactory) throws BeansException {
        for (String beanName : beanFactory.getBeanNamesForAnnotation(GrpcService.class)) {
            beanFactory.registerSingleton(beanName + "BindableService", createSpringRpcServiceFactoryBean(beanFactory, beanName));
        }
    }

    private FactoryBean<SpringRpcService> createSpringRpcServiceFactoryBean(
            ConfigurableListableBeanFactory beanFactory,
            String beanName
    ) {
        return new FactoryBean<SpringRpcService>() {
            @Override
            public SpringRpcService getObject() {
                return new SpringRpcService(serviceFactory.create(beanFactory.getBean(beanName)));
            }

            @Override
            public Class<?> getObjectType() {
                return SpringRpcService.class;
            }
        };
    }
}
