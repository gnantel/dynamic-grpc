package com.gerardnantel.grpc.test;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.gerardnantel.grpc.test.TestService;

@Configuration
public class TestConfiguration {
    @Bean
    public TestService testService() {
        return new TestService();
    }
}
