package com.gerardnantel.grpc.spring;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gerardnantel.grpc.GrpcClient;
import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.IGrpcClient;
import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.gerardnantel.grpc.test.StreamNumber;
import com.gerardnantel.grpc.test.StreamResult;
import com.google.protobuf.WrappersProto;
import io.grpc.ManagedChannel;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.grpc.client.ChannelBuilderOptions;
import org.springframework.grpc.client.GrpcChannelFactory;
import org.springframework.grpc.client.ImportGrpcClients;
import org.springframework.grpc.server.GrpcServerFactory;

/** Verifies named channel selection, schema validation and application overrides in client-only Boot contexts. */
class DynamicGrpcClientConfigurationTest {
    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withPropertyValues("spring.grpc.server.enabled=false", "spring.grpc.client.channel.numbers.target=localhost:9091")
            .withUserConfiguration(ClientOnlyConfiguration.class);

    @Test
    void registersAClientWithoutStartingAServer() {
        runner.run(context -> {
            assertThat(context).doesNotHaveBean(GrpcServerFactory.class);
            assertThat(context.getBean(NumberClient.class)).isInstanceOf(IGrpcClient.class);
        });
    }

    @Test
    void usesTheSelectedChannelAndApplicationMapper() {
        var channels = mock(GrpcChannelFactory.class);
        var channel = mock(ManagedChannel.class);
        when(channels.supports("numbers")).thenReturn(true);
        when(channels.createChannel(eq("numbers"), any(ChannelBuilderOptions.class))).thenReturn(channel);
        var mapper = mock(ProtoMapper.class);
        var client = mock(NumberClient.class);
        when(mapper.createClient(NumberClient.class, channel)).thenReturn(client);
        runner.withBean(GrpcChannelFactory.class, () -> channels)
                .withBean(ProtoMapper.class, () -> mapper)
                .run(context -> {
                    assertThat(context).hasSingleBean(ProtoMapper.class);
                    assertThat(context.getBean(NumberClient.class)).isSameAs(client);
                    verify(channels).createChannel(eq("numbers"), any(ChannelBuilderOptions.class));
                });
    }

    @Test
    void preservesAnExplicitlyRegisteredClient() {
        NumberClient replacement = mock(NumberClient.class);
        runner.withBean("numberClient", NumberClient.class, () -> replacement)
                .run(context -> assertThat(context.getBean(NumberClient.class)).isSameAs(replacement));
    }

    @Test
    void checksTheConfiguredSchemaWhenResolvingTheClient() {
        runner.withBean(ProtoSchema.class, () -> ProtoSchema.from(WrappersProto.getDescriptor()))
                .run(
                        context -> assertThatThrownBy(() -> context.getBean(NumberClient.class))
                                .hasRootCauseInstanceOf(IllegalArgumentException.class)
                                .hasStackTraceContaining("schema contains no such service descriptor")
                );
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    @ImportGrpcClients(target = "numbers", types = NumberClient.class, factory = DynamicGrpcStubFactory.class)
    private static class ClientOnlyConfiguration {
    }

    @GrpcClient(name = "example.Numbers")
    private interface NumberClient {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        StreamResult format(StreamNumber request);
    }
}
