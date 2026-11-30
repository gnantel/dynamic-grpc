package com.gerardnantel.grpc.spring;

import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.ProtoMapper;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.lang.NonNull;

/**
 * Registers annotated service beans for discovery by the Spring gRPC starter.
 */
class GrpcServiceDiscoverer implements BeanFactoryPostProcessor {
    private final ProtoMapper protoMapper;

    GrpcServiceDiscoverer(ProtoMapper protoMapper) {
        this.protoMapper = protoMapper;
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
                return new SpringRpcService(protoMapper.createBindableService(beanFactory.getBean(beanName)));
            }

            @Override
            public Class<?> getObjectType() {
                return SpringRpcService.class;
            }
        };
    }
}
