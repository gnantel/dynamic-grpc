package com.gerardnantel.grpc.moduletest;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import io.grpc.MethodDescriptor;
import io.grpc.stub.StreamObserver;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * Provides the Java messages, enum, service, and byte marshaller used by public enum mapper tests.
 */
public final class ProtoMapperEnumFixture {
    private ProtoMapperEnumFixture() {
    }

    @ProtoMessage(url = "test.EnumShapes")
    public static class EnumShapesMessage {
        @ProtoField(1)
        DescriptorStatus scalar;

        @ProtoField(2)
        NestedStatusMessage nested;

        @ProtoField(3)
        List<DescriptorStatus> repeated;

        @ProtoField(4)
        Map<Integer, DescriptorStatus> statusById;

        public EnumShapesMessage() {
        }
    }

    @ProtoMessage(url = "test.NestedStatus")
    public static class NestedStatusMessage {
        @ProtoField(1)
        DescriptorStatus status;

        public NestedStatusMessage() {
        }
    }

    @GrpcService(name = "test.EnumService")
    public static class EnumEchoService {
        private final EnumShapesMessage response;
        EnumShapesMessage request;

        public EnumEchoService() {
            this(null);
        }

        EnumEchoService(EnumShapesMessage response) {
            this.response = response;
        }

        @GrpcMethod(name = "Echo")
        public void echo(EnumShapesMessage request, StreamObserver<EnumShapesMessage> responseObserver) {
            this.request = request;
            responseObserver.onNext(response == null ? request : response);
            responseObserver.onCompleted();
        }
    }

    // Java declaration order intentionally differs from protobuf descriptor order.
    public enum DescriptorStatus {
        SECOND,
        FIRST,
        THIRD
    }

    static final class RawBytesMarshaller implements MethodDescriptor.Marshaller<byte[]> {
        @Override
        public InputStream stream(byte[] value) {
            return new ByteArrayInputStream(value);
        }

        @Override
        public byte[] parse(InputStream stream) {
            try {
                return stream.readAllBytes();
            } catch (IOException exception) {
                throw new IllegalStateException(exception);
            }
        }
    }
}
