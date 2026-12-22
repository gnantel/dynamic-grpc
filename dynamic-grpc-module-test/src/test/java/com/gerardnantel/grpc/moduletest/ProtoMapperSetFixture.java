package com.gerardnantel.grpc.moduletest;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.UInt32;
import io.grpc.stub.StreamObserver;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Provides set-shaped messages and an echo service for public mapper tests.
 */
public final class ProtoMapperSetFixture {
    private ProtoMapperSetFixture() {
    }

    @ProtoMessage(url = "test.SetShapes")
    @SuppressWarnings("NonApiType")
    public static class RepeatedSetMessage {
        @ProtoField(1)
        Set<Integer> numbers;

        @ProtoField(2)
        LinkedHashSet<String> names;

        @ProtoField(3)
        Set<RepeatedSetStatus> statuses;

        @ProtoField(4)
        Set<RepeatedSetElement> nested;

        @ProtoField(5)
        GenericSetParent<String> inheritedNames;

        @ProtoField(6)
        Set<@UInt32 Integer> unsignedNumbers;

        @ProtoField(7)
        HashSet<String> initializedHashNames = new HashSet<>(initialHashNames());

        @ProtoField(8)
        Set<String> initializedImmutableNames = initialImmutableNames();

        @ProtoField(9)
        GenericSetTypeVariableParent<Set<Integer>> typeVariableSet;

        @ProtoField(10)
        Set<Integer> initializedEmptyPackedNumbers = Set.of(21);

        @ProtoField(11)
        Set<Integer> emptyPackedNumbers;

        public RepeatedSetMessage() {
        }
    }

    @ProtoMessage(url = "test.NestedSet")
    public static class RepeatedSetElement {
        @ProtoField(1)
        int value;

        public RepeatedSetElement() {
        }
    }

    @ProtoMessage(url = "test.GenericSetParent")
    public static class GenericSetParent<ValueType> {
        @ProtoField(1)
        Set<ValueType> values;

        public GenericSetParent() {
        }
    }

    @ProtoMessage(url = "test.GenericSetTypeVariableParent")
    public static class GenericSetTypeVariableParent<CollectionType extends Set<Integer>> {
        @ProtoField(1)
        CollectionType values;

        public GenericSetTypeVariableParent() {
        }
    }

    @GrpcService(name = "test.SetService")
    public static class RepeatedSetEchoService {
        RepeatedSetMessage request;

        @GrpcMethod(name = "Echo")
        public void echo(RepeatedSetMessage request, StreamObserver<RepeatedSetMessage> responseObserver) {
            this.request = request;
            responseObserver.onNext(request);
            responseObserver.onCompleted();
        }
    }

    public enum RepeatedSetStatus {
        FIRST,
        SECOND,
        THIRD
    }

    static Set<String> initialHashNames() {
        return new HashSet<>(List.of("hash-seed", "shared"));
    }

    static Set<String> initialImmutableNames() {
        return Set.of("immutable-seed", "shared");
    }
}
