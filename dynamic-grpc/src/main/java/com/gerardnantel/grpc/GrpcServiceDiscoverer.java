package com.gerardnantel.grpc;

import com.gerardnantel.grpc.service.RpcService;
import com.gerardnantel.grpc.service.RpcServiceFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.lang.NonNull;

/**
 * Discovers beans annotated with {@link GrpcService} and creates corresponding {@link RpcService} implementations for each.
 *
 * Implemented as a {@link BeanFactoryPostProcessor} in order to support the grpc-spring-boot-starter package. The RpcService class is
 * annotated with the grpc-spring-boot-starter GrpcService annotation and it implements the same discovery mechanism for locating beans that
 * are annotated with it. However, those beans must exist in the Spring ApplicationContext before it attempts to discover them. In order to
 * do so, we implement BeanFactoryPostProcessor which allows us to register singleton beans eagerly before most other beans are created.
 *
 * We use a {@link FactoryBean} approach which only actually creates the real service bean when it is requested by the
 * grpc-spring-boot-starter bean discoverer. This is because when postprocessing the {@link org.springframework.beans.factory.BeanFactory},
 * most beans are not yet created and it's likely that the actual RpcService service bean is not yet created (only defined at this point).
 * By using a FactoryBean instead, we register a FactoryBean instance which Spring knows that the first time it's accessed, will actually
 * create the real underlying bean instance, in our case, the real RpcService instance, annotated with the grpc-spring-boot-starter
 * GrpcService annotation.
 */
class GrpcServiceDiscoverer implements BeanFactoryPostProcessor {
    private final RpcServiceFactory serviceFactory;

    GrpcServiceDiscoverer(RpcServiceFactory serviceFactory) {
        this.serviceFactory = serviceFactory;
    }

    @Override
    public void postProcessBeanFactory(@NonNull ConfigurableListableBeanFactory configurableListableBeanFactory) throws BeansException {
        for (String beanName : configurableListableBeanFactory.getBeanNamesForAnnotation(GrpcService.class)) {
            configurableListableBeanFactory.registerSingleton(
                    beanName
                            + "BindableService",
                    new FactoryBean<RpcService>() {
                        @Override
                        public RpcService getObject() {
                            return serviceFactory.create(configurableListableBeanFactory.getBean(beanName));
                        }

                        @Override
                        public Class<?> getObjectType() {
                            return RpcService.class;
                        }
                    }
            );
        }
    }
}
