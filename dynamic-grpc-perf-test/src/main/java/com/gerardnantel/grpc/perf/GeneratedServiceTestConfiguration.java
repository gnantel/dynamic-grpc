package com.gerardnantel.grpc.perf;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures the generated service performance scenario.
 */
@Configuration
@ConditionalOnProperty(value = "test.server", havingValue = "generated")
class GeneratedServiceTestConfiguration {
    @Bean
    GeneratedService generatedService() {
        return new GeneratedService();
    }

    //    @Bean
    //    public GeneratedServiceTestRunner generatedServiceTestRunner(ApplicationContext applicationContext,
    //                                                                 GeneratedService generatedService) {
    //        return new GeneratedServiceTestRunner(applicationContext, generatedService, generatedMessageGenerator());
    //    }

    @Bean
    public GeneratedMessageGenerator generatedMessageGenerator() {
        return new GeneratedMessageGenerator();
    }
}
