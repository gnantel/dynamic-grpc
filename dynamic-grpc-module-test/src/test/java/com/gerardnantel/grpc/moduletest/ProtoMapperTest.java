package com.gerardnantel.grpc.moduletest;

import static org.junit.Assert.assertEquals;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.gerardnantel.grpc.protobuf.Any;
import com.google.protobuf.ByteString;
import com.google.protobuf.CodedOutputStream;
import io.grpc.BindableService;
import io.grpc.CallOptions;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.MethodDescriptor;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.ClientCalls;
import io.grpc.stub.StreamObserver;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import org.junit.Test;

/**
 * Verifies plain-Java service binding and protobuf Any decoding without a Spring application context.
 */
public class ProtoMapperTest {
    @Test
    public void bindsAndCallsServiceWithoutSpring() throws Exception {
        BindableService service = new ProtoMapper().createBindableService(new PlainJavaEchoService());
        MethodDescriptor<PlainJavaEchoMessage, PlainJavaEchoMessage> methodDescriptor = getOnlyMethodDescriptor(service);
        MethodDescriptor<byte[], PlainJavaEchoMessage> rawRequestMethodDescriptor = methodDescriptor.toBuilder(
                new ByteArrayMarshaller(),
                methodDescriptor.getResponseMarshaller()
        ).build();
        Server server = ServerBuilder.forPort(0).directExecutor().addService(service).build().start();
        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", server.getPort()).usePlaintext().build();

        try {
            PlainJavaEchoMessage response = ClientCalls.blockingUnaryCall(
                    channel,
                    rawRequestMethodDescriptor,
                    CallOptions.DEFAULT,
                    createRequestBytes()
            );
            assertEquals("hello", response.text);
            assertEquals("nested", response.any.getValue(PlainJavaAnyPayload.class).text);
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

    private byte[] createRequestBytes() throws IOException {
        byte[] payloadBytes = createPayloadBytes("nested");
        byte[] anyBytes = createAnyBytes(payloadBytes);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CodedOutputStream codedOutput = CodedOutputStream.newInstance(output);
        codedOutput.writeString(1, "hello");
        codedOutput.writeByteArray(2, anyBytes);
        codedOutput.writeByteArray(3, createPayloadBytes("registered"));
        codedOutput.flush();
        return output.toByteArray();
    }

    private byte[] createPayloadBytes(String text) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CodedOutputStream codedOutput = CodedOutputStream.newInstance(output);
        codedOutput.writeString(1, text);
        codedOutput.flush();
        return output.toByteArray();
    }

    private byte[] createAnyBytes(byte[] payloadBytes) {
        return com.google.protobuf.Any.newBuilder()
                .setTypeUrl("type.googleapis.com/" + PlainJavaAnyPayload.class.getName())
                .setValue(ByteString.copyFrom(payloadBytes))
                .build()
                .toByteArray();
    }

    /**
     * Provides the mapped request and response used by the plain-Java test service.
     */
    @ProtoMessage
    public static class PlainJavaEchoMessage {
        @ProtoField(1)
        private String text;

        @ProtoField(2)
        private Any any;

        @ProtoField(3)
        @SuppressWarnings("UnusedVariable")
        private PlainJavaAnyPayload registeredPayload;

        public PlainJavaEchoMessage() {
        }

    }

    /**
     * Provides the mapped payload decoded from the protobuf Any value.
     */
    @ProtoMessage
    public static class PlainJavaAnyPayload {
        @ProtoField(1)
        private String text;

        public PlainJavaAnyPayload() {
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

    private static final class ByteArrayMarshaller implements MethodDescriptor.Marshaller<byte[]> {
        @Override
        public InputStream stream(byte[] value) {
            return new ByteArrayInputStream(value);
        }

        @Override
        public byte[] parse(InputStream stream) {
            try {
                return stream.readAllBytes();
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
        }
    }
}
