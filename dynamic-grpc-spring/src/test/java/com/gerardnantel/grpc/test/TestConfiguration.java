package com.gerardnantel.grpc.test;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * Provides the annotated service used by Spring Boot integration tests.
 */
@SpringBootConfiguration
@EnableAutoConfiguration
class TestConfiguration {
    @Bean
    public TestService testService() {
        return new TestService();
    }
}
