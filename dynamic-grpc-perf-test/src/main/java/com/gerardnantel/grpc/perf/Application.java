package com.gerardnantel.grpc.perf;

import net.devh.boot.grpc.server.autoconfigure.GrpcServerAutoConfiguration;
import net.devh.boot.grpc.server.autoconfigure.GrpcServerFactoryAutoConfiguration;
import org.springframework.boot.Banner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Starts the dynamic-versus-generated gRPC performance harness.
 */
@SpringBootApplication(exclude = {GrpcServerAutoConfiguration.class, GrpcServerFactoryAutoConfiguration.class})
public class Application {
    public static void main(String[] args) {
        System.setProperty("logging.level.ROOT", "ERROR");

        SpringApplication application = new SpringApplication(Application.class);
        application.setBannerMode(Banner.Mode.OFF);
        application.run(args);
    }
}
