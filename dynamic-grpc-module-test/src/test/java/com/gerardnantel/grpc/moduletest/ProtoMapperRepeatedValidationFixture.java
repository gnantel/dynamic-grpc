package com.gerardnantel.grpc.moduletest;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import io.grpc.stub.StreamObserver;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;

/**
 * Provides invalid repeated shapes and a compatible control service for schema-free validation tests.
 */
public final class ProtoMapperRepeatedValidationFixture {
    private ProtoMapperRepeatedValidationFixture() {
    }

    @ProtoMessage
    public static class IncompatibleSetDeclarationMessage {
        @ProtoField(1)
        SortedSet<String> names;

        public IncompatibleSetDeclarationMessage() {
        }
    }

    @GrpcService
    public static class IncompatibleSetDeclarationService {
        @GrpcMethod
        public void echo(
                IncompatibleSetDeclarationMessage request,
                StreamObserver<IncompatibleSetDeclarationMessage> responseObserver
        ) {
            responseObserver.onNext(request);
            responseObserver.onCompleted();
        }
    }

    @ProtoMessage
    public static class ByteArraySetMessage {
        @ProtoField(1)
        Set<byte[]> payloads;

        public ByteArraySetMessage() {
        }
    }

    @GrpcService
    public static class ByteArraySetService {
        @GrpcMethod
        public void echo(ByteArraySetMessage request, StreamObserver<ByteArraySetMessage> responseObserver) {
            responseObserver.onNext(request);
            responseObserver.onCompleted();
        }
    }

    @ProtoMessage
    public static class CustomSetDeclarationMessage {
        @ProtoField(1)
        Names names;

        public CustomSetDeclarationMessage() {
        }
    }

    public static class Names extends LinkedHashSet<String> {
        private static final long serialVersionUID = 1L;
    }

    @GrpcService
    public static class CustomSetDeclarationService {
        @GrpcMethod
        public void echo(
                CustomSetDeclarationMessage request,
                StreamObserver<CustomSetDeclarationMessage> responseObserver
        ) {
            responseObserver.onNext(request);
            responseObserver.onCompleted();
        }
    }

    @ProtoMessage
    @SuppressWarnings("rawtypes")
    public static class RawSetDeclarationMessage {
        @ProtoField(1)
        Set names;

        public RawSetDeclarationMessage() {
        }
    }

    @GrpcService
    public static class RawSetDeclarationService {
        @GrpcMethod
        public void echo(
                RawSetDeclarationMessage request,
                StreamObserver<RawSetDeclarationMessage> responseObserver
        ) {
            responseObserver.onNext(request);
            responseObserver.onCompleted();
        }
    }

    @ProtoMessage
    public static class CompatibleSetMessage {
        @ProtoField(1)
        Set<String> names;

        public CompatibleSetMessage() {
        }
    }

    @GrpcService
    public static class CompatibleSetService {
        @GrpcMethod
        public void echo(CompatibleSetMessage request, StreamObserver<CompatibleSetMessage> responseObserver) {
            responseObserver.onNext(request);
            responseObserver.onCompleted();
        }
    }

    @ProtoMessage
    public static class GenericResolvedSetMessage<CollectionType extends Set<Integer>> {
        @ProtoField(1)
        CollectionType values;

        public GenericResolvedSetMessage() {
        }
    }

    @GrpcService
    public static class IncompatibleGenericResolvedSetService {
        @GrpcMethod
        public void echo(
                GenericResolvedSetMessage<SortedSet<Integer>> request,
                StreamObserver<GenericResolvedSetMessage<SortedSet<Integer>>> responseObserver
        ) {
            responseObserver.onNext(request);
            responseObserver.onCompleted();
        }
    }

    @GrpcService
    public static class CompatibleGenericResolvedSetService {
        @GrpcMethod
        public void echo(
                GenericResolvedSetMessage<Set<Integer>> request,
                StreamObserver<GenericResolvedSetMessage<Set<Integer>>> responseObserver
        ) {
            responseObserver.onNext(request);
            responseObserver.onCompleted();
        }
    }

    @ProtoMessage
    public static class GenericSingularCollectionMessage<ValueType> {
        @ProtoField(1)
        ValueType values;

        public GenericSingularCollectionMessage() {
        }
    }

    @GrpcService
    public static class GenericSingularSetService {
        @GrpcMethod
        public void echo(
                GenericSingularCollectionMessage<Set<Integer>> request,
                StreamObserver<GenericSingularCollectionMessage<Set<Integer>>> responseObserver
        ) {
            responseObserver.onNext(request);
            responseObserver.onCompleted();
        }
    }

    @ProtoMessage
    public static class NestedSetElementMessage {
        @ProtoField(1)
        Set<Set<String>> values;

        public NestedSetElementMessage() {
        }
    }

    @GrpcService
    public static class NestedSetElementService {
        @GrpcMethod
        public void echo(NestedSetElementMessage request, StreamObserver<NestedSetElementMessage> responseObserver) {
            responseObserver.onNext(request);
            responseObserver.onCompleted();
        }
    }

    @ProtoMessage
    public static class MapSetElementMessage {
        @ProtoField(1)
        Set<Map<String, String>> values;

        public MapSetElementMessage() {
        }
    }

    @GrpcService
    public static class MapSetElementService {
        @GrpcMethod
        public void echo(MapSetElementMessage request, StreamObserver<MapSetElementMessage> responseObserver) {
            responseObserver.onNext(request);
            responseObserver.onCompleted();
        }
    }

    @ProtoMessage
    public static class ArraySetElementMessage {
        @ProtoField(1)
        Set<String[]> values;

        public ArraySetElementMessage() {
        }
    }

    @GrpcService
    public static class ArraySetElementService {
        @GrpcMethod
        public void echo(ArraySetElementMessage request, StreamObserver<ArraySetElementMessage> responseObserver) {
            responseObserver.onNext(request);
            responseObserver.onCompleted();
        }
    }

}
