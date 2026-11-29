package com.gerardnantel.grpc.test;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Provides the annotated service used by Spring Boot integration tests.
 */
@Configuration
public class TestConfiguration {
    @Bean
    public TestService testService() {
        return new TestService();
    }
}
