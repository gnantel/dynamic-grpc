package com.gerardnantel.grpc.perf.client;

import com.gerardnantel.grpc.perf.RandomMessageGenerator;
import com.gerardnantel.grpc.test.generated.TestGrpc;
import com.gerardnantel.grpc.test.generated.TestMessage;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

/** Configures the generated gRPC client performance scenario. */
@Configuration
@ConditionalOnProperty(value = "test.client", havingValue = "generated")
public class GeneratedClientConfiguration {
    @Autowired
    private Environment environment;

    @Bean
    public GeneratedClient generatedClient() {
        return new GeneratedClient(TestGrpc.newBlockingStub(clientChannel()));
    }

    @Bean(destroyMethod = "shutdown")
    public ManagedChannel clientChannel() {
        return ManagedChannelBuilder.forAddress("localhost", 9090)
                                    .usePlaintext()
                                    .build();
    }

    @Bean
    public GeneratedClientRunner<TestMessage> generatedClientRunner(ApplicationContext applicationContext) {
        return new GeneratedClientRunner<>(applicationContext, randomMessageGenerator(), generatedClient());
    }

    @Bean
    public RandomMessageGenerator randomMessageGenerator() {
        UUID seed = environment.getProperty("test.seed", UUID.class, UUID.randomUUID());
        return new RandomMessageGenerator(seed.getLeastSignificantBits());
    }
}
