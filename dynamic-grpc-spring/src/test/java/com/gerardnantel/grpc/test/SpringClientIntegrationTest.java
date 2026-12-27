package com.gerardnantel.grpc.test;

import static com.gerardnantel.grpc.test.StreamNumber.number;
import static org.assertj.core.api.Assertions.assertThat;

import com.gerardnantel.grpc.GrpcClient;
import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.IGrpcClient;
import com.gerardnantel.grpc.MethodType;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.gerardnantel.grpc.spring.DynamicGrpcStubFactory;
import com.gerardnantel.grpc.test.generated.StreamingOuterClass;
import io.grpc.stub.StreamObserver;
import java.util.Iterator;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.grpc.test.autoconfigure.AutoConfigureTestGrpcTransport;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.grpc.client.ImportGrpcClients;
import org.springframework.grpc.server.service.GrpcServiceDiscoverer;

/** Exercises imported dynamic clients alongside the implementation of their shared contract on Spring's in-process transport. */
@SpringBootTest(
        classes = {SpringClientIntegrationTest.StreamingClientTestConfiguration.class, StreamingService.class},
        webEnvironment = SpringBootTest.WebEnvironment.NONE
)
@AutoConfigureTestGrpcTransport
@Timeout(10)
class SpringClientIntegrationTest {
    @Autowired
    @Qualifier("remoteStreamingContract")
    private StreamingContract remote;

    @Autowired
    private CountdownClient countdown;

    @Autowired
    private GrpcServiceDiscoverer discoverer;

    @Test
    void registersOnlyTheLocalImplementationAndCallsItThroughTheSharedContract() throws Exception {
        assertThat(remote).isInstanceOf(IGrpcClient.class);
        assertThat(discoverer.listServiceNames()).containsOnlyOnce("com.gerardnantel.Streaming");
        var result = new SumResult();
        var requests = remote.sum(result);
        requests.onNext(number(3));
        requests.onNext(number(4));
        requests.onCompleted();
        assertThat(result.get(5, TimeUnit.SECONDS)).isEqualTo("7");
    }

    @Test
    void injectsAnIndependentPartialContract() {
        assertThat(countdown.countDown(number(2))).toIterable().extracting(reply -> reply.value).containsExactly("2", "1");
    }

    /** Limits schema validation to the streaming service while using Boot's actual client and server auto-configuration. */
    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    @ImportGrpcClients(types = {StreamingContract.class, CountdownClient.class}, prefix = "remote", factory = DynamicGrpcStubFactory.class)
    static class StreamingClientTestConfiguration {
        @Bean
        ProtoSchema streamingServiceSchema() {
            return ProtoSchema.from(StreamingOuterClass.getDescriptor());
        }
    }

    @GrpcClient(name = "com.gerardnantel.Streaming")
    private interface CountdownClient {
        @GrpcMethod(type = MethodType.SERVER_STREAMING)
        Iterator<StreamResult> countDown(StreamNumber request);
    }

    private static final class SumResult extends CompletableFuture<String> implements StreamObserver<StreamResult> {
        @Override
        public void onNext(StreamResult result) {
            complete(result.value);
        }

        @Override
        public void onError(Throwable failure) {
            completeExceptionally(failure);
        }

        @Override
        public void onCompleted() {
        }
    }
}
