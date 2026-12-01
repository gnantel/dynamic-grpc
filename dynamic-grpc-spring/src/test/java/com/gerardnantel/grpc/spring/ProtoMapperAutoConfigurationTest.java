package com.gerardnantel.grpc.spring;

import static org.assertj.core.api.Assertions.assertThat;

import com.gerardnantel.grpc.spring.scanned.ScannedGrpcService;
import com.gerardnantel.grpc.test.TestService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.ChildBeanDefinition;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.grpc.server.autoconfigure.GrpcServerAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.type.AnnotationMetadata;

/**
 * Verifies that auto-configuration discovers each annotated service through Spring gRPC.
 */
class ProtoMapperAutoConfigurationTest {
    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ProtoMapperAutoConfiguration.class));

    @Test
    void discoversBeanServices() {
        contextRunner.withUserConfiguration(TwoAnnotatedGrpcServicesConfiguration.class).run(context -> {
            DynamicGrpcServiceDiscoverer discoverer = context.getBean(DynamicGrpcServiceDiscoverer.class);

            assertThat(discoverer.findServices()).hasSize(2);
        });
    }

    @Test
    void discoversComponentScannedServicesAndFactoryProducts() {
        contextRunner.withUserConfiguration(DynamicGrpcComponentScanConfiguration.class).run(context -> {
            DynamicGrpcServiceDiscoverer discoverer = context.getBean(DynamicGrpcServiceDiscoverer.class);

            assertThat(discoverer.findServices()).hasSize(3);
        });
    }

    @Test
    void skipsAbstractServicesAndDiscoversConcreteChildren() {
        contextRunner.withUserConfiguration(AbstractAndConcreteGrpcServiceConfiguration.class).run(context -> {
            DynamicGrpcServiceDiscoverer discoverer = context.getBean(DynamicGrpcServiceDiscoverer.class);

            assertThat(discoverer.findServices()).hasSize(1);
        });
    }

    @Test
    void discoversServicesFromLaterAutoConfiguration() {
        contextRunner
                .withConfiguration(AutoConfigurations.of(BetweenMapperAndServerGrpcServiceAutoConfiguration.class))
                .run(context -> {
                    DynamicGrpcServiceDiscoverer discoverer = context.getBean(DynamicGrpcServiceDiscoverer.class);

                    assertThat(discoverer.findServices()).hasSize(1);
                });
    }

    /**
     * Provides multiple annotated services to the auto-configuration test.
     */
    @Configuration
    static class TwoAnnotatedGrpcServicesConfiguration {
        @Bean
        TestService firstService() {
            return new TestService();
        }

        @Bean
        TestService secondService() {
            return new TestService();
        }
    }

    /**
     * Scans annotated components and configuration used to verify runtime discovery.
     */
    @Configuration
    @ComponentScan(basePackageClasses = ScannedGrpcService.class)
    static class DynamicGrpcComponentScanConfiguration {
    }

    /**
     * Imports inherited bean definitions used to verify abstract service handling.
     */
    @Configuration
    @Import(AbstractAndConcreteGrpcServiceRegistrar.class)
    static class AbstractAndConcreteGrpcServiceConfiguration {
    }

    /**
     * Registers an abstract annotated service template and its concrete child.
     */
    static class AbstractAndConcreteGrpcServiceRegistrar implements ImportBeanDefinitionRegistrar {
        @Override
        public void registerBeanDefinitions(AnnotationMetadata importingClassMetadata, BeanDefinitionRegistry registry) {
            RootBeanDefinition abstractService = new RootBeanDefinition(TestService.class);
            abstractService.setAbstract(true);
            registry.registerBeanDefinition("abstractGrpcService", abstractService);
            registry.registerBeanDefinition("concreteGrpcService", new ChildBeanDefinition("abstractGrpcService"));
        }
    }

    /**
     * Provides an annotated service after dynamic-grpc auto-configuration but before Boot's server.
     */
    @AutoConfiguration(
            after = ProtoMapperAutoConfiguration.class,
            before = GrpcServerAutoConfiguration.class
    )
    static class BetweenMapperAndServerGrpcServiceAutoConfiguration {
        @Bean
        TestService laterService() {
            return new TestService();
        }
    }
}
