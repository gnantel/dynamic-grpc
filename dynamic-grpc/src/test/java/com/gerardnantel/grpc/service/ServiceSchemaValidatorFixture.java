package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.MethodType;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.google.protobuf.DescriptorProtos.DescriptorProto;
import com.google.protobuf.DescriptorProtos.FieldDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.DescriptorProtos.MethodDescriptorProto;
import com.google.protobuf.DescriptorProtos.ServiceDescriptorProto;
import com.google.protobuf.Descriptors.FileDescriptor;
import io.grpc.stub.StreamObserver;

/**
 * Provides annotated services and protobuf descriptors for service schema validation tests.
 */
final class ServiceSchemaValidatorFixture {
    private static final String PACKAGE_NAME = "example";
    private static final String REQUEST_NAME = PACKAGE_NAME + ".Request";
    private static final String RESPONSE_NAME = PACKAGE_NAME + ".Response";

    private ServiceSchemaValidatorFixture() {
    }

    static ProtoSchema compatibleSchema() throws Exception {
        return schema("Echo", rpc("Call", false, false));
    }

    static ProtoSchema schemaWithMethod(String methodName) throws Exception {
        return schema("Echo", rpc(methodName, false, false));
    }

    static ProtoSchema streamingSchema(boolean clientStreaming, boolean serverStreaming) throws Exception {
        return schema("Echo", rpc("Call", clientStreaming, serverStreaming));
    }

    static ProtoSchema schemaWithService(String serviceName) throws Exception {
        return schema(serviceName, rpc("Call", false, false));
    }

    private static ProtoSchema schema(String serviceName, MethodDescriptorProto method) throws Exception {
        FileDescriptorProto file = FileDescriptorProto.newBuilder()
                .setName("service-validation.proto")
                .setPackage(PACKAGE_NAME)
                .addMessageType(message("Request"))
                .addMessageType(message("Response"))
                .addService(ServiceDescriptorProto.newBuilder().setName(serviceName).addMethod(method))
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
                .build();
    }

    private static MethodDescriptorProto rpc(String name, boolean clientStreaming, boolean serverStreaming) {
        return MethodDescriptorProto.newBuilder()
                .setName(name)
                .setInputType("." + REQUEST_NAME)
                .setOutputType("." + RESPONSE_NAME)
                .setClientStreaming(clientStreaming)
                .setServerStreaming(serverStreaming)
                .build();
    }

    /**
     * Maps exactly to the compatible protobuf request descriptor.
     */
    @ProtoMessage(url = REQUEST_NAME)
    @SuppressWarnings("UnusedVariable")
    static class CompatibleRequest {
        @ProtoField(1)
        private int value;

        public CompatibleRequest() {
        }
    }

    /**
     * Maps exactly to the compatible protobuf response descriptor.
     */
    @ProtoMessage(url = RESPONSE_NAME)
    @SuppressWarnings("UnusedVariable")
    static class CompatibleResponse {
        @ProtoField(1)
        private int value;

        public CompatibleResponse() {
        }
    }

    /**
     * Deliberately names the wrong protobuf request descriptor.
     */
    @ProtoMessage(url = "example.OtherRequest")
    @SuppressWarnings("UnusedVariable")
    static class WrongRequest {
        @ProtoField(1)
        private int value;

        public WrongRequest() {
        }
    }

    /**
     * Deliberately names the wrong protobuf response descriptor.
     */
    @ProtoMessage(url = "example.OtherResponse")
    @SuppressWarnings("UnusedVariable")
    static class WrongResponse {
        @ProtoField(1)
        private int value;

        public WrongResponse() {
        }
    }

    /**
     * Provides a service compatible with the fixture schema.
     */
    @GrpcService(name = "example.Echo")
    static class CompatibleService {
        @GrpcMethod(name = "Call")
        public void call(CompatibleRequest request, StreamObserver<CompatibleResponse> responses) {
            responses.onCompleted();
        }
    }

    /**
     * Provides a client-streaming service compatible with the fixture schema.
     */
    @GrpcService(name = "example.Echo")
    static class ClientStreamingService {
        @GrpcMethod(name = "Call", type = MethodType.CLIENT_STREAMING)
        public StreamObserver<CompatibleRequest> call(StreamObserver<CompatibleResponse> responses) {
            return null;
        }
    }

    /**
     * Provides a server-streaming service compatible with the fixture schema.
     */
    @GrpcService(name = "example.Echo")
    static class ServerStreamingService {
        @GrpcMethod(name = "Call", type = MethodType.SERVER_STREAMING)
        public void call(CompatibleRequest request, StreamObserver<CompatibleResponse> responses) {
            responses.onCompleted();
        }
    }

    /**
     * Provides a bidirectional-streaming service compatible with the fixture schema.
     */
    @GrpcService(name = "example.Echo")
    static class BidiStreamingService {
        @GrpcMethod(name = "Call", type = MethodType.BIDI_STREAMING)
        public StreamObserver<CompatibleRequest> call(StreamObserver<CompatibleResponse> responses) {
            return null;
        }
    }

    /**
     * Deliberately declares a service name absent from the fixture schema.
     */
    @GrpcService(name = "example.Missing")
    static class WrongService {
        @GrpcMethod(name = "Call")
        public void call(CompatibleRequest request, StreamObserver<CompatibleResponse> responses) {
            responses.onCompleted();
        }
    }

    /**
     * Deliberately declares an RPC name absent from the fixture schema.
     */
    @GrpcService(name = "example.Echo")
    static class MissingMethodService {
        @GrpcMethod(name = "Missing")
        public void missing(CompatibleRequest request, StreamObserver<CompatibleResponse> responses) {
            responses.onCompleted();
        }
    }

    /**
     * Deliberately maps the wrong request and response message names.
     */
    @GrpcService(name = "example.Echo")
    static class WrongMessagesService {
        @GrpcMethod(name = "Call")
        public void call(WrongRequest request, StreamObserver<WrongResponse> responses) {
            responses.onCompleted();
        }
    }

    /**
     * Deliberately maps two Java methods to the same protobuf RPC.
     */
    @GrpcService(name = "example.Echo")
    static class DuplicateMethodService {
        @GrpcMethod(name = "Call")
        public void first(CompatibleRequest request, StreamObserver<CompatibleResponse> responses) {
            responses.onCompleted();
        }

        @GrpcMethod(name = "Call")
        public void second(CompatibleRequest request, StreamObserver<CompatibleResponse> responses) {
            responses.onCompleted();
        }
    }
}
