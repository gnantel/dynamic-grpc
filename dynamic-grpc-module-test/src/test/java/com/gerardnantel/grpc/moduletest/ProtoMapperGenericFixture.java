package com.gerardnantel.grpc.moduletest;

import com.gerardnantel.grpc.Fixed64;
import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.UInt32;
import io.grpc.stub.StreamObserver;
import java.util.List;

/**
 * Models generic fields whose Java type comes from the RPC signature or whose wire encoding comes from an annotation inside a parameterized
 * message.
 */
final class ProtoMapperGenericFixture {
    private ProtoMapperGenericFixture() {
    }

    @GrpcService(name = "test.GenericService")
    static class GenericEchoService {
        @GrpcMethod
        public void echo(GenericParent<Long> request, StreamObserver<GenericParent<Long>> responses) {
            responses.onNext(request);
            responses.onCompleted();
        }
    }

    @ProtoMessage(url = "test.GenericParent")
    public static class GenericParent<ValueType> {
        @ProtoField(1)
        Fixed64Box<ValueType> single;

        @ProtoField(2)
        List<Box<@Fixed64 Long>> fixedValues;

        @ProtoField(3)
        Holder<Box<@Fixed64 Long>> nested;

        @ProtoField(4)
        GenericListWrapper<@UInt32 Integer> unsignedList;
    }

    @ProtoMessage(url = "test.Fixed64Box")
    public static class Fixed64Box<ValueType> {
        @ProtoField(1)
        @Fixed64
        ValueType value;
    }

    @ProtoMessage(url = "test.Box")
    public static class Box<ValueType> {
        @ProtoField(1)
        ValueType value;
    }

    @ProtoMessage(url = "test.Holder")
    public static class Holder<ValueType> {
        @ProtoField(1)
        ValueType item;
    }

    @ProtoMessage(url = "test.GenericListWrapper")
    public static class GenericListWrapper<ValueType> {
        @ProtoField(1)
        List<ValueType> values;
    }
}
