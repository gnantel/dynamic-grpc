package com.gerardnantel.grpc.moduletest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.gerardnantel.grpc.GrpcClient;
import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.Descriptors.FileDescriptor;
import com.google.protobuf.Int32Value;
import com.google.protobuf.StringValue;
import com.google.protobuf.TextFormat;
import com.google.protobuf.UnknownFieldSet;
import com.google.protobuf.WrappersProto;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.MethodDescriptor;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.ServerServiceDefinition;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.protobuf.ProtoUtils;
import io.grpc.stub.ServerCalls;
import io.grpc.stub.StreamObserver;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** Calls a server built with protobuf's own wrapper messages to check client wire compatibility across the module boundary. */
public class ProtoMapperClientTest {
    private Server server;
    private ManagedChannel channel;

    @Before
    public void startServer() throws IOException {
        var method = MethodDescriptor.<Int32Value, StringValue>newBuilder()
                .setFullMethodName("example.Numbers/Format")
                .setType(MethodDescriptor.MethodType.UNARY)
                .setRequestMarshaller(ProtoUtils.marshaller(Int32Value.getDefaultInstance()))
                .setResponseMarshaller(ProtoUtils.marshaller(StringValue.getDefaultInstance()))
                .build();
        var service = ServerServiceDefinition.builder("example.Numbers")
                .addMethod(method, ServerCalls.asyncUnaryCall(ProtoMapperClientTest::format))
                .addMethod(
                        method.toBuilder().setFullMethodName("example.Numbers/Other").build(),
                        ServerCalls.asyncUnaryCall(ProtoMapperClientTest::format)
                )
                .build();
        server = ServerBuilder.forPort(0).addService(service).build().start();
        channel = ManagedChannelBuilder.forAddress("localhost", server.getPort()).usePlaintext().build();
    }

    private static void format(Int32Value request, StreamObserver<StringValue> responses) {
        if (request.getValue() < 0) {
            responses.onError(Status.INVALID_ARGUMENT.withDescription("negative number").asRuntimeException());
            return;
        }
        responses.onNext(StringValue.of("value=" + request.getValue()));
        responses.onCompleted();
    }

    @After
    public void shutdown() {
        channel.shutdownNow();
        server.shutdownNow();
    }

    @Test
    public void callsIndependentServerWithInheritedClientMethod() throws Exception {
        Numbers client = new ProtoMapper().createClient(Numbers.class, channel);
        assertCalls(client);
    }

    private void assertCalls(FormatOperation<IntegerRequest> operation) throws Exception {
        ResultObserver rejected = new ResultObserver();
        operation.render(input(-1), rejected);
        var failure = assertThrows(ExecutionException.class, rejected::await);
        Status status = Status.fromThrowable(failure.getCause());
        assertEquals(Status.Code.INVALID_ARGUMENT, status.getCode());
        assertEquals("negative number", status.getDescription());
        assertFalse(channel.isShutdown());

        ResultObserver accepted = new ResultObserver();
        operation.render(input(42), accepted);
        assertEquals("value=42", accepted.await());
        assertFalse(channel.isShutdown());
    }

    private static IntegerRequest input(int value) {
        IntegerRequest request = new IntegerRequest();
        request.value = value;
        return request;
    }

    @Test
    public void callsSpecializedOverrideThroughGenericParent() throws Exception {
        assertCalls(new ProtoMapper().createClient(SpecializedNumbers.class, channel));
    }

    @Test
    public void sharedSubsetBindsAsClientButNotAsServerOnTheSameMapper() throws Exception {
        var mapper = new ProtoMapper(schema());
        SharedSubset server = (request, responses) -> responses.onCompleted();
        SharedSubset client = mapper.createClient(SharedSubset.class, channel);

        var failure = assertThrows(IllegalArgumentException.class, () -> mapper.createBindableService(server));
        assertTrue(
                failure.getMessage(),
                failure.getMessage().contains("no Java method mapped to protobuf descriptor example.Numbers.Other")
        );

        assertCalls(client);
        assertCalls(mapper.createClient(SharedSubset.class, channel));
    }

    private static ProtoSchema schema() throws Exception {
        var file = FileDescriptorProto.newBuilder();
        TextFormat.merge("""
                name: "numbers.proto"
                package: "example"
                syntax: "proto3"
                dependency: "google/protobuf/wrappers.proto"
                service {
                  name: "Numbers"
                  method { name: "Format" input_type: ".google.protobuf.Int32Value" output_type: ".google.protobuf.StringValue" }
                  method { name: "Other" input_type: ".google.protobuf.Int32Value" output_type: ".google.protobuf.StringValue" }
                }
                """, file);
        return ProtoSchema.from(FileDescriptor.buildFrom(file.build(), new FileDescriptor[] {WrappersProto.getDescriptor()}));
    }

    @Test
    public void validatesOnlyDeclaredRpcsAndRecoversAfterFailedBinding() throws Exception {
        var mapper = new ProtoMapper(schema());
        var failure = assertThrows(IllegalArgumentException.class, () -> mapper.createClient(InvalidNumbers.class, channel));
        assertTrue(failure.getMessage(), failure.getMessage().contains("incompatible response"));
        SharedNumbers client = mapper.createClient(SharedNumbers.class, channel);
        assertCalls(client::format);
        assertCalls(mapper.createClient(Numbers.class, channel));
    }

    @Test(timeout = 10000)
    public void mixesBlockingAndObserverMethodsOnOneClient() throws Exception {
        var client = new ProtoMapper(schema()).createClient(MixedNumbersClient.class, channel);
        var failure = assertThrows(StatusRuntimeException.class, () -> client.other(input(-1)));
        assertEquals(Status.Code.INVALID_ARGUMENT, failure.getStatus().getCode());
        assertEquals("negative number", failure.getStatus().getDescription());
        assertEquals("value=17", client.other(input(17)).value);
        assertCalls(client);
    }

    @Test(timeout = 10000)
    public void resolvesInheritedFutureReturnTypeWithSchema() throws Exception {
        var client = new ProtoMapper(schema()).createClient(FutureNumbersClient.class, channel);
        assertEquals("value=23", client.other(input(23)).get(5, TimeUnit.SECONDS).value);
        assertCalls(client);
    }

    @Test(timeout = 10000)
    public void infersRecordComponentsForClientCalls() throws Exception {
        var client = new ProtoMapper(schema()).createClient(RecordClient.class, channel);
        var reply = client.format(new NumberRequest(42));
        assertEquals("value=42", reply.value());
        assertEquals(UnknownFieldSet.getDefaultInstance(), reply.unknown());
    }

    @GrpcClient(name = "example.Numbers")
    private interface RecordClient {
        @GrpcMethod
        NumberReply format(NumberRequest request);
    }

    @ProtoMessage(url = "google.protobuf.Int32Value")
    private record NumberRequest(int value) {
    }

    @ProtoMessage(url = "google.protobuf.StringValue")
    private record NumberReply(UnknownFieldSet unknown, String value) {
    }

    @GrpcClient(name = "example.Numbers")
    private interface FutureNumbersClient
            extends
                FormatOperation<IntegerRequest>,
                UnaryOperation<IntegerRequest, CompletableFuture<StringResponse>> {
    }

    @GrpcClient(name = "example.Numbers")
    private interface MixedNumbersClient extends FormatOperation<IntegerRequest>, UnaryOperation<IntegerRequest, StringResponse> {
    }

    private interface UnaryOperation<Request, Response> {
        @GrpcMethod
        Response other(Request request);
    }

    private interface FormatOperation<T> {
        @GrpcMethod(name = "Format")
        void render(T request, StreamObserver<StringResponse> responses);
    }

    @GrpcClient(name = "example.Numbers")
    private interface Numbers extends FormatOperation<IntegerRequest> {
    }

    @GrpcService(name = "example.Numbers")
    private interface SharedSubset extends FormatOperation<IntegerRequest> {
    }

    @GrpcClient(name = "example.Numbers")
    private interface SpecializedNumbers extends FormatOperation<IntegerRequest> {
        @Override
        @GrpcMethod(name = "Format")
        void render(IntegerRequest request, StreamObserver<StringResponse> responses);
    }

    @GrpcService(name = "example.Numbers")
    private interface SharedNumbers {
        @GrpcMethod
        void format(IntegerRequest request, StreamObserver<StringResponse> responses);
    }

    @GrpcClient(name = "example.Numbers")
    private interface InvalidNumbers {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void format(IntegerRequest request, StreamObserver<IntegerRequest> responses);
    }

    @ProtoMessage(url = "google.protobuf.Int32Value")
    public static class IntegerRequest {
        @ProtoField(1)
        int value;
    }

    @ProtoMessage(url = "google.protobuf.StringValue")
    public static class StringResponse {
        @ProtoField(1)
        String value;
    }

    private static final class ResultObserver implements StreamObserver<StringResponse> {
        private final CompletableFuture<String> result = new CompletableFuture<>();
        private String value;

        @Override
        public void onNext(StringResponse response) {
            value = response.value;
        }

        @Override
        public void onError(Throwable error) {
            result.completeExceptionally(error);
        }

        @Override
        public void onCompleted() {
            result.complete(value);
        }

        private String await() throws Exception {
            return result.get(5, TimeUnit.SECONDS);
        }
    }
}
