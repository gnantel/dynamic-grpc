package com.gerardnantel.grpc.perf;

import com.gerardnantel.grpc.message.MessageParserRegistry;
import com.gerardnantel.grpc.test.TestService;
import net.devh.boot.grpc.server.autoconfigure.GrpcServerAutoConfiguration;
import net.devh.boot.grpc.server.autoconfigure.GrpcServerFactoryAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * Configures the dynamic service performance scenario.
 */
@Configuration
@ConditionalOnProperty(value = "test.server", havingValue = "dynamic")
@Import({GrpcServerAutoConfiguration.class, GrpcServerFactoryAutoConfiguration.class})
public class DynamicServiceTestConfiguration {
    @Bean
    public TestService testService() {
        return new TestService();
    }

    //    @Bean
    //    public DynamicServiceTestRunner dynamicServiceTestRunner(ApplicationContext applicationContext,
    //                                                             DynamicMessageGenerator messageGenerator) {
    //        return new DynamicServiceTestRunner(applicationContext, testService(), messageGenerator);
    //    }

    @Bean
    public DynamicMessageGenerator dynamicMessageGenerator(MessageParserRegistry messageParserRegistry) {
        return new DynamicMessageGenerator(messageParserRegistry);
    }
}
