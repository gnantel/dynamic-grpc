package com.gerardnantel.grpc.test;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TestConfiguration {
    @Bean
    public TestService testService() {
        return new TestService();
    }
}
