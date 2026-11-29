package com.gerardnantel.grpc.perf.client;

import com.gerardnantel.grpc.perf.IMessageGenerator;
import java.util.Arrays;
import java.util.LongSummaryStatistics;
import java.util.concurrent.TimeUnit;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;

/** Measures request latency through a generated gRPC client. */
class GeneratedClientRunner<T> implements ApplicationRunner {
    private final ApplicationContext applicationContext;
    private final IMessageGenerator<T> messageGenerator;
    private final ITestClient<T> client;
    private final Environment environment;

    GeneratedClientRunner(ApplicationContext applicationContext, IMessageGenerator<T> messageGenerator, ITestClient<T> client) {
        this.applicationContext = applicationContext;
        this.messageGenerator = messageGenerator;
        this.client = client;
        this.environment = applicationContext.getEnvironment();
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        System.out.println("Starting service performance test");

        int numRequests = environment.getProperty("test.requests", Integer.class, 1000);

        System.out.println("Executing " + numRequests + " requests");

        long[] callDurations = new long[numRequests];

        // Do a warm up call
        client.testUnary(messageGenerator.generate());

        for (int i = 0; i < numRequests; ++i) {
            T message = messageGenerator.generate();

            long start = System.nanoTime();
            client.testUnary(message);
            callDurations[i] = System.nanoTime() - start;
        }

        LongSummaryStatistics stats = Arrays.stream(callDurations)
                .summaryStatistics();

        Arrays.sort(callDurations);

        int percent95Index = numRequests - (int) (0.05 * numRequests) - 1;

        long percent95 = callDurations[numRequests - (int) (0.05 * numRequests) - 1];
        long percent99 = callDurations[numRequests - (int) (0.01 * numRequests) - 1];

        double percent95Average = Arrays.stream(callDurations, 0, percent95Index + 1)
                .average()
                .orElse(0.0);

        System.out.println("Test complete");
        System.out.println();
        System.out.println("***************************************************");
        System.out.println("Duration of all calls: " + toMicroseconds(stats.getSum()) + " microseconds");
        System.out.println("Minimum call duration: " + toMicroseconds(stats.getMin()) + " microseconds");
        System.out.println("Maximum call duration: " + toMicroseconds(stats.getMax()) + " microseconds");
        System.out.println("Average call duration: " + toMicroseconds((long) stats.getAverage()) + " microseconds");
        System.out.println("95th percentile: " + toMicroseconds(percent95) + " microseconds");
        System.out.println("99th percentile: " + toMicroseconds(percent99) + " microseconds");
        System.out.println("Average of 95th percentile: " + toMicroseconds((long) percent95Average) + " microseconds");
        System.out.println("***************************************************");
        System.out.println();

        SpringApplication.exit(applicationContext);
    }

    private long toMicroseconds(long nanoseconds) {
        return TimeUnit.MICROSECONDS.convert(nanoseconds, TimeUnit.NANOSECONDS);
    }
}
