package com.gerardnantel.grpc.perf;

import net.devh.boot.grpc.server.autoconfigure.GrpcServerAutoConfiguration;
import net.devh.boot.grpc.server.autoconfigure.GrpcServerFactoryAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * Configures the generated service performance scenario.
 */
@Configuration
@ConditionalOnProperty(value = "test.server", havingValue = "generated")
@Import({GrpcServerAutoConfiguration.class, GrpcServerFactoryAutoConfiguration.class})
public class GeneratedServiceTestConfiguration {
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
