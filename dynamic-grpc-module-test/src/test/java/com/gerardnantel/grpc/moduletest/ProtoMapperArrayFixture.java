package com.gerardnantel.grpc.moduletest;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.Fixed64;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.UInt32;
import io.grpc.MethodDescriptor;
import io.grpc.stub.StreamObserver;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * Provides array-shaped messages and an echo service for public mapper tests.
 */
public final class ProtoMapperArrayFixture {
    private ProtoMapperArrayFixture() {
    }

    @ProtoMessage(url = "test.ArrayShapes")
    public static class RepeatedArrayMessage {
        @ProtoField(1)
        int[] numbers;

        @ProtoField(2)
        String[] names;

        @ProtoField(3)
        ArrayElementStatus[] statuses;

        @ProtoField(4)
        ArrayElementMessage[] nested;

        @ProtoField(5)
        byte[][] payloads;

        @ProtoField(6)
        @UInt32
        int[] unsignedNumbers;

        @ProtoField(7)
        StringArrayWrapper<String> strings;

        @ProtoField(8)
        GenericArrayWrapper<@UInt32 Integer> unsignedArray;

        @ProtoField(9)
        GenericListWrapper<@UInt32 Integer> unsignedList;

        @ProtoField(10)
        Box<@Fixed64 Long>[] fixed64Boxes;

        @ProtoField(11)
        GenericParent<Long> inheritedBoxes;

        public RepeatedArrayMessage() {
        }
    }

    @ProtoMessage(url = "test.NestedArray")
    public static class ArrayElementMessage {
        @ProtoField(1)
        int value;

        public ArrayElementMessage() {
        }
    }

    @ProtoMessage(url = "test.StringArrayWrapper")
    public static class StringArrayWrapper<ValueType> {
        @ProtoField(1)
        ValueType[] values;

        public StringArrayWrapper() {
        }
    }

    @ProtoMessage(url = "test.GenericArrayWrapper")
    public static class GenericArrayWrapper<ValueType> {
        @ProtoField(1)
        ValueType[] values;

        public GenericArrayWrapper() {
        }
    }

    @ProtoMessage(url = "test.GenericListWrapper")
    public static class GenericListWrapper<ValueType> {
        @ProtoField(1)
        List<ValueType> values;

        public GenericListWrapper() {
        }
    }

    @ProtoMessage(url = "test.Box")
    public static class Box<ValueType> {
        @ProtoField(1)
        ValueType value;

        public Box() {
        }
    }

    @ProtoMessage(url = "test.GenericParent")
    public static class GenericParent<ValueType> {
        @ProtoField(1)
        Fixed64Box<ValueType>[] boxes;

        @ProtoField(2)
        Fixed64Box<ValueType> single;

        @ProtoField(3)
        List<Box<@Fixed64 Long>> fixedValues;

        @ProtoField(4)
        Holder<Box<@Fixed64 Long>> nested;

        public GenericParent() {
        }
    }

    @ProtoMessage(url = "test.Holder")
    public static class Holder<ValueType> {
        @ProtoField(1)
        ValueType item;
    }

    @ProtoMessage(url = "test.Fixed64Box")
    public static class Fixed64Box<ValueType> {
        @ProtoField(1)
        @Fixed64
        ValueType value;

        public Fixed64Box() {
        }
    }

    @GrpcService(name = "test.ArrayService")
    public static class RepeatedArrayEchoService {
        RepeatedArrayMessage request;

        @GrpcMethod(name = "Echo")
        public void echo(RepeatedArrayMessage request, StreamObserver<RepeatedArrayMessage> responseObserver) {
            this.request = request;
            responseObserver.onNext(request);
            responseObserver.onCompleted();
        }
    }

    public enum ArrayElementStatus {
        FIRST,
        SECOND,
        THIRD
    }

    static final class RawRequestMarshaller implements MethodDescriptor.Marshaller<byte[]> {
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
