package com.gerardnantel.grpc.spring;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.gerardnantel.grpc.test.StreamNumber;
import com.gerardnantel.grpc.test.StreamResult;
import io.grpc.Channel;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.Test;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.aop.target.HotSwappableTargetSource;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;

/** Only the implementation of a shared contract should be exported, even when Spring wraps a client in another proxy. */
class ClientDiscoveryTest {
    @Test
    void registersOnlyTheServerForASharedContract() {
        Numbers client = new ProtoMapper().createClient(Numbers.class, mock(Channel.class));
        Numbers wrapped = (Numbers) new ProxyFactory(client).getProxy();
        ProxyFactory opaque = new ProxyFactory(client);
        opaque.setOpaque(true);
        ProxyFactory contractOnly = new ProxyFactory(client);
        contractOnly.setInterfaces(Numbers.class);
        contractOnly.setOpaque(true);
        Numbers swappable = ProxyFactory.getProxy(Numbers.class, new HotSwappableTargetSource(client));
        Numbers server = (request, responses) -> responses.onCompleted();
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(ProtoMapperAutoConfiguration.class))
                .withUserConfiguration(ScopedClientConfiguration.class)
                .withBean("client", Numbers.class, () -> client)
                .withBean("wrapped", Numbers.class, () -> wrapped)
                .withBean("opaque", Numbers.class, () -> (Numbers) opaque.getProxy())
                .withBean("contractOnly", Numbers.class, () -> (Numbers) contractOnly.getProxy())
                .withBean("swappable", Numbers.class, () -> swappable)
                .withBean("server", Numbers.class, () -> server)
                .run(
                        context -> assertThat(context.getBean(DynamicGrpcServiceDiscoverer.class).listServiceNames())
                                .containsExactly("example.Numbers")
                );
    }

    @Configuration(proxyBeanMethods = false)
    private static class ScopedClientConfiguration {
        @Bean
        @Scope(value = "prototype", proxyMode = ScopedProxyMode.INTERFACES)
        Numbers scopedClient() {
            return new ProtoMapper().createClient(Numbers.class, mock(Channel.class));
        }
    }

    @GrpcService(name = "example.Numbers")
    private interface Numbers {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void format(StreamNumber number, StreamObserver<StreamResult> responses);
    }
}
