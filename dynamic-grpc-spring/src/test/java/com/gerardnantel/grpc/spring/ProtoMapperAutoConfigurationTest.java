package com.gerardnantel.grpc.spring;

import static com.gerardnantel.grpc.spring.SpringValidationEnumFixture.statusDescriptor;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.gerardnantel.grpc.spring.scanned.ScannedGrpcService;
import com.gerardnantel.grpc.test.TestService;
import com.google.protobuf.AnyProto;
import com.google.protobuf.DescriptorProtos.DescriptorProto;
import com.google.protobuf.DescriptorProtos.FieldDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.DescriptorProtos.MethodDescriptorProto;
import com.google.protobuf.DescriptorProtos.ServiceDescriptorProto;
import com.google.protobuf.Descriptors.FileDescriptor;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.ChildBeanDefinition;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.grpc.server.autoconfigure.GrpcServerAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.type.AnnotationMetadata;

/**
 * Verifies that auto-configuration discovers each annotated service through Spring gRPC.
 */
class ProtoMapperAutoConfigurationTest {
    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ProtoMapperAutoConfiguration.class));

    @Test
    void discoversBeanServices() {
        contextRunner.withUserConfiguration(TwoAnnotatedGrpcServicesConfiguration.class).run(context -> {
            DynamicGrpcServiceDiscoverer discoverer = context.getBean(DynamicGrpcServiceDiscoverer.class);

            assertThat(discoverer.findServices()).hasSize(2);
        });
    }

    @Test
    void discoversServicesWithoutSchemaBean() {
        contextRunner.withUserConfiguration(OneAnnotatedGrpcServiceConfiguration.class).run(context -> {
            assertThat(context).doesNotHaveBean(ProtoSchema.class);

            DynamicGrpcServiceDiscoverer discoverer = context.getBean(DynamicGrpcServiceDiscoverer.class);
            assertThat(discoverer.findServices()).hasSize(1);
        });
    }

    @Test
    void validatesServicesAndMapsEnumsWhenSchemaBeanExists() {
        contextRunner.withUserConfiguration(ValidatedGrpcServiceConfiguration.class).run(context -> {
            DynamicGrpcServiceDiscoverer discoverer = context.getBean(DynamicGrpcServiceDiscoverer.class);

            assertThat(discoverer.findServices()).hasSize(1);
        });
    }

    @Test
    void rejectsInvalidSchemaBeforeDiscoveringService() {
        contextRunner.withUserConfiguration(InvalidSchemaGrpcServiceConfiguration.class).run(context -> {
            DynamicGrpcServiceDiscoverer discoverer = context.getBean(DynamicGrpcServiceDiscoverer.class);

            assertThatThrownBy(discoverer::findServices)
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("schema contains no such service descriptor");
        });
    }

    @Test
    void discoversComponentScannedServicesAndFactoryProducts() {
        contextRunner.withUserConfiguration(DynamicGrpcComponentScanConfiguration.class).run(context -> {
            DynamicGrpcServiceDiscoverer discoverer = context.getBean(DynamicGrpcServiceDiscoverer.class);

            assertThat(discoverer.findServices()).hasSize(3);
        });
    }

    @Test
    void skipsAbstractServicesAndDiscoversConcreteChildren() {
        contextRunner.withUserConfiguration(AbstractAndConcreteGrpcServiceConfiguration.class).run(context -> {
            DynamicGrpcServiceDiscoverer discoverer = context.getBean(DynamicGrpcServiceDiscoverer.class);

            assertThat(discoverer.findServices()).hasSize(1);
        });
    }

    @Test
    void discoversServicesFromLaterAutoConfiguration() {
        contextRunner
                .withConfiguration(AutoConfigurations.of(BetweenMapperAndServerGrpcServiceAutoConfiguration.class))
                .run(context -> {
                    DynamicGrpcServiceDiscoverer discoverer = context.getBean(DynamicGrpcServiceDiscoverer.class);

                    assertThat(discoverer.findServices()).hasSize(1);
                });
    }

    /**
     * Provides multiple annotated services to the auto-configuration test.
     */
    @Configuration
    static class TwoAnnotatedGrpcServicesConfiguration {
        @Bean
        TestService firstService() {
            return new TestService();
        }

        @Bean
        TestService secondService() {
            return new TestService();
        }
    }

    /**
     * Provides one annotated service without schema validation.
     */
    @Configuration
    static class OneAnnotatedGrpcServiceConfiguration {
        @Bean
        TestService service() {
            return new TestService();
        }
    }

    /**
     * Provides one annotated service and its generated protobuf schema.
     */
    @Configuration
    static class ValidatedGrpcServiceConfiguration {
        @Bean
        ValidatedService service() {
            return new ValidatedService();
        }

        @Bean
        ProtoSchema protoSchema() throws Exception {
            return validatedSchema();
        }
    }

    private static ProtoSchema validatedSchema() throws Exception {
        FileDescriptorProto file = FileDescriptorProto.newBuilder()
                .setName("spring-validation.proto")
                .setPackage("example")
                .addMessageType(message("Request"))
                .addMessageType(message("Response"))
                .addEnumType(statusDescriptor())
                .addService(
                        ServiceDescriptorProto.newBuilder()
                                .setName("Validated")
                                .addMethod(
                                        MethodDescriptorProto.newBuilder()
                                                .setName("Call")
                                                .setInputType(".example.Request")
                                                .setOutputType(".example.Response")
                                )
                )
                .build();
        return ProtoSchema.from(FileDescriptor.buildFrom(file, new FileDescriptor[0]));
    }

    private static DescriptorProto message(String name) {
        return DescriptorProto.newBuilder()
                .setName(name)
                .addField(
                        FieldDescriptorProto.newBuilder()
                                .setName("value")
                                .setNumber(1)
                                .setType(FieldDescriptorProto.Type.TYPE_INT32)
                )
                .addField(
                        FieldDescriptorProto.newBuilder()
                                .setName("status")
                                .setNumber(2)
                                .setType(FieldDescriptorProto.Type.TYPE_ENUM)
                                .setTypeName(".example.ValidationStatus")
                )
                .build();
    }

    /**
     * Provides one annotated service and a schema that does not define it.
     */
    @Configuration
    static class InvalidSchemaGrpcServiceConfiguration {
        @Bean
        ValidatedService service() {
            return new ValidatedService();
        }

        @Bean
        ProtoSchema protoSchema() {
            return ProtoSchema.from(AnyProto.getDescriptor());
        }
    }

    /**
     * Provides the schema-compatible service used by Spring validation tests.
     */
    @GrpcService(name = "example.Validated")
    static class ValidatedService {
        @GrpcMethod(name = "Call")
        public void call(ValidatedRequest request, StreamObserver<ValidatedResponse> responses) {
            responses.onCompleted();
        }
    }

    /**
     * Provides the schema-compatible Spring test request.
     */
    @ProtoMessage(url = "example.Request")
    @SuppressWarnings("UnusedVariable")
    static class ValidatedRequest {
        @ProtoField(1)
        private int value;

        @ProtoField(2)
        private SpringValidationEnumFixture.ValidationStatus status;

        public ValidatedRequest() {
        }
    }

    /**
     * Provides the schema-compatible Spring test response.
     */
    @ProtoMessage(url = "example.Response")
    @SuppressWarnings("UnusedVariable")
    static class ValidatedResponse {
        @ProtoField(1)
        private int value;

        @ProtoField(2)
        private SpringValidationEnumFixture.ValidationStatus status;

        public ValidatedResponse() {
        }

    }

    /**
     * Scans annotated components and configuration used to verify runtime discovery.
     */
    @Configuration
    @ComponentScan(basePackageClasses = ScannedGrpcService.class)
    static class DynamicGrpcComponentScanConfiguration {
    }

    /**
     * Imports inherited bean definitions used to verify abstract service handling.
     */
    @Configuration
    @Import(AbstractAndConcreteGrpcServiceRegistrar.class)
    static class AbstractAndConcreteGrpcServiceConfiguration {
    }

    /**
     * Registers an abstract annotated service template and its concrete child.
     */
    static class AbstractAndConcreteGrpcServiceRegistrar implements ImportBeanDefinitionRegistrar {
        @Override
        public void registerBeanDefinitions(AnnotationMetadata importingClassMetadata, BeanDefinitionRegistry registry) {
            RootBeanDefinition abstractService = new RootBeanDefinition(TestService.class);
            abstractService.setAbstract(true);
            registry.registerBeanDefinition("abstractGrpcService", abstractService);
            registry.registerBeanDefinition("concreteGrpcService", new ChildBeanDefinition("abstractGrpcService"));
        }
    }

    /**
     * Provides an annotated service after dynamic-grpc auto-configuration but before Boot's server.
     */
    @AutoConfiguration(
            after = ProtoMapperAutoConfiguration.class,
            before = GrpcServerAutoConfiguration.class
    )
    static class BetweenMapperAndServerGrpcServiceAutoConfiguration {
        @Bean
        TestService laterService() {
            return new TestService();
        }
    }
}
