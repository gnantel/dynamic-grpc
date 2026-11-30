package com.gerardnantel.grpc.moduletest;

import static org.junit.Assert.assertEquals;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.mapper.ProtoMapper;
import io.grpc.BindableService;
import io.grpc.CallOptions;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.MethodDescriptor;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.ClientCalls;
import io.grpc.stub.StreamObserver;
import org.junit.Test;

/**
 * Verifies plain-Java service binding without a Spring application context.
 */
public class ProtoMapperTest {
    @Test
    public void bindsAndCallsServiceWithoutSpring() throws Exception {
        BindableService service = new ProtoMapper().createBindableService(new PlainJavaEchoService());
        MethodDescriptor<PlainJavaEchoMessage, PlainJavaEchoMessage> methodDescriptor = getOnlyMethodDescriptor(service);
        Server server = ServerBuilder.forPort(0).directExecutor().addService(service).build().start();
        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", server.getPort()).usePlaintext().build();

        try {
            PlainJavaEchoMessage response = ClientCalls.blockingUnaryCall(
                    channel,
                    methodDescriptor,
                    CallOptions.DEFAULT,
                    new PlainJavaEchoMessage("hello")
            );
            assertEquals("hello", response.text);
        } finally {
            channel.shutdownNow();
            server.shutdownNow();
        }
    }

    @SuppressWarnings("unchecked")
    private MethodDescriptor<PlainJavaEchoMessage, PlainJavaEchoMessage> getOnlyMethodDescriptor(BindableService service) {
        return (MethodDescriptor<PlainJavaEchoMessage, PlainJavaEchoMessage>) service.bindService()
                .getMethods()
                .iterator()
                .next()
                .getMethodDescriptor();
    }

    /**
     * Provides the mapped request and response used by the plain-Java test service.
     */
    @ProtoMessage
    public static class PlainJavaEchoMessage {
        @ProtoField(1)
        private String text;

        public PlainJavaEchoMessage() {
        }

        PlainJavaEchoMessage(String text) {
            this.text = text;
        }
    }

    /**
     * Echoes mapped messages through the plain-Java dynamic service.
     */
    @GrpcService(name = "test.EchoService")
    public static class PlainJavaEchoService {
        @GrpcMethod(name = "Echo")
        public void echo(PlainJavaEchoMessage request, StreamObserver<PlainJavaEchoMessage> responseObserver) {
            responseObserver.onNext(request);
            responseObserver.onCompleted();
        }
    }
}
