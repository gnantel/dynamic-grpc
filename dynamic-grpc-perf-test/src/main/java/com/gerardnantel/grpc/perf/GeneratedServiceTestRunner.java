package com.gerardnantel.grpc.perf;

import com.gerardnantel.grpc.test.generated.TestMessage;
import java.util.concurrent.TimeUnit;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ApplicationContext;

/**
 * Measures request handling through the generated gRPC service.
 */
public class GeneratedServiceTestRunner implements ApplicationRunner {
    private final ApplicationContext applicationContext;
    private final GeneratedService generatedService;
    private final IMessageGenerator<TestMessage> messageGenerator;

    GeneratedServiceTestRunner(
            ApplicationContext applicationContext,
            GeneratedService generatedService,
            IMessageGenerator<TestMessage> messageGenerator
    ) {
        this.applicationContext = applicationContext;
        this.generatedService = generatedService;
        this.messageGenerator = messageGenerator;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        System.out.println("Generated service performance test");

        int numRequests = applicationContext.getEnvironment().getProperty("test.requests", Integer.class, 100_000);

        System.out.println(
                "Generating "
                        + numRequests
                        + " test messages"
        );
        TestMessage[] messages = messageGenerator.generate(numRequests);

        System.out.println(
                "Executing "
                        + numRequests
                        + " requests"
        );

        long start = System.nanoTime();

        for (int i = 0; i < numRequests; ++i) {
            generatedService.testUnary(messages[i], new NoOpStreamObserver<>());
        }

        long duration = System.nanoTime()
                - start;

        System.out.println("Test complete");
        System.out.println();
        System.out.println("***************************************************");
        System.out.println(
                "Duration: "
                        + TimeUnit.MICROSECONDS.convert(duration, TimeUnit.NANOSECONDS)
                        + " microseconds"
        );
        System.out.println("***************************************************");
        System.out.println();

        SpringApplication.exit(applicationContext);
    }
}
