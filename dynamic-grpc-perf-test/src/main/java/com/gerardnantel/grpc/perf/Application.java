package com.gerardnantel.grpc.perf;

import java.util.Map;
import org.springframework.boot.Banner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

/**
 * Starts the dynamic-versus-generated gRPC performance harness.
 */
@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        System.setProperty("logging.level.ROOT", "ERROR");

        SpringApplication application = new SpringApplication(Application.class);
        configureClientOnlyMode(application);
        application.setBannerMode(Banner.Mode.OFF);
        application.run(args);
    }

    private static void configureClientOnlyMode(SpringApplication application) {
        application.addInitializers(Application::disableGrpcServerForClientOnlyMode);
    }

    private static void disableGrpcServerForClientOnlyMode(ConfigurableApplicationContext context) {
        ConfigurableEnvironment environment = context.getEnvironment();
        if (environment.containsProperty("test.client") && !environment.containsProperty("test.server")) {
            environment.getPropertySources()
                    .addLast(
                            new MapPropertySource(
                                    "dynamicGrpcClientOnly",
                                    Map.of("spring.grpc.server.enabled", "false")
                            )
                    );
        }
    }
}
