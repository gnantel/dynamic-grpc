package com.gerardnantel.grpc.spring.scanned;

import com.gerardnantel.grpc.test.TestService;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Provides component-scanned bean methods and factory products for auto-configuration tests.
 */
@Configuration
public class ScannedGrpcConfiguration {
    @Bean
    TestService configuredGrpcService() {
        return new TestService();
    }

    @Bean
    FactoryBean<TestService> factoryGrpcService() {
        return new AnnotatedGrpcServiceFactoryBean();
    }

    /**
     * Creates an annotated service through Spring's FactoryBean contract.
     */
    private static final class AnnotatedGrpcServiceFactoryBean implements FactoryBean<TestService> {
        @Override
        public TestService getObject() {
            return new TestService();
        }

        @Override
        public Class<?> getObjectType() {
            return TestService.class;
        }
    }
}
