package com.gerardnantel.grpc.moduletest;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.OneOf;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.ProtoUnknownFields;
import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.google.protobuf.ByteString;
import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.UnknownFieldSet;
import io.grpc.MethodDescriptor;
import io.grpc.stub.StreamObserver;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;

/** Exercises canonical construction across a module boundary with wire order distinct from both component and field-number order. */
public class ProtoMapperRecordTest {
    @Test
    public void constructsOnceAfterAccumulatingAllFields() throws Exception {
        int before = Order.CONSTRUCTIONS.get();
        var method = bind(new ProtoMapper());
        assertEquals(before, Order.CONSTRUCTIONS.get());
        Order order = method.parseRequest(orderBytes().newInput());
        assertEquals(before + 1, Order.CONSTRUCTIONS.get());
        assertEquals(new Customer("Alex"), order.customer());
        assertEquals(4, order.quantity());
        assertEquals(List.of("a", "b"), order.tags());
        assertEquals(Map.of("x", 3), order.counts());
        assertArrayEquals(new int[] {7, 8}, order.samples());
        assertNull(order.note());
        assertEquals(Integer.valueOf(0), order.code());
        assertEquals(List.of(9L), order.unknown().getField(42).getVarintList());

        Order copy = method.parseResponse(method.streamResponse(order));
        assertEquals(order.customer(), copy.customer());
        assertEquals(order.tags(), copy.tags());
        assertEquals(order.counts(), copy.counts());
        assertEquals(order.code(), copy.code());
        assertArrayEquals(order.samples(), copy.samples());
        assertEquals(order.unknown(), copy.unknown());
    }

    private static ByteString orderBytes() throws IOException {
        var bytes = ByteString.newOutput();
        var output = CodedOutputStream.newInstance(bytes);
        output.writeString(6, "discard");
        output.writeString(4, "a");
        output.writeInt32(3, 1);
        output.writeBytes(5, ByteString.copyFrom(new byte[] {10, 1, 'x', 16, 3}));
        output.writeInt32(2, 7);
        output.writeMessage(1, com.google.protobuf.StringValue.of("Alex"));
        output.writeInt32(42, 9);
        output.writeBytes(2, ByteString.copyFrom(new byte[] {8}));
        output.writeInt32(7, 0);
        output.writeString(4, "b");
        output.writeInt32(3, 4);
        output.flush();
        return bytes.toByteString();
    }

    @Test
    public void usesJavaDefaultsAndAnEmptyUnknownFieldSet() {
        Order order = bind(new ProtoMapper()).parseRequest(ByteString.EMPTY.newInput());
        assertEquals(0, order.quantity());
        assertNull(order.customer());
        assertNull(order.tags());
        assertNull(order.counts());
        assertNull(order.samples());
        assertNull(order.note());
        assertNull(order.code());
        assertEquals(UnknownFieldSet.getDefaultInstance(), order.unknown());
    }

    @Test
    public void preservesConstructorFailureAndRejectsMalformedInputBeforeConstruction() {
        var method = bind(new ProtoMapper());
        int before = Order.CONSTRUCTIONS.get();
        int nestedBefore = Customer.CONSTRUCTIONS.get();
        assertThrows(IllegalStateException.class, () -> method.parseRequest(ByteString.copyFrom(new byte[] {10, 4}).newInput()));
        assertEquals(nestedBefore, Customer.CONSTRUCTIONS.get());
        assertEquals(before, Order.CONSTRUCTIONS.get());
        var invalid = ByteString.copyFrom(new byte[] {24, 99});
        var failure = assertThrows(IllegalStateException.class, () -> method.parseRequest(invalid.newInput()));
        assertTrue(failure.getMessage(), failure.getMessage().contains(Order.class.getName()));
        assertEquals(before + 1, Order.CONSTRUCTIONS.get());
    }

    @Test
    public void rejectsUnmappedComponentsBeforeRegistration() {
        var mapper = new ProtoMapper();
        IncompleteService invalid = (request, responses) -> responses.onCompleted();
        var failure = assertThrows(IllegalArgumentException.class, () -> mapper.createBindableService(invalid));
        assertTrue(failure.getMessage(), failure.getMessage().contains("Incomplete.missing"));
        assertEquals(0, bind(mapper).parseRequest(ByteString.EMPTY.newInput()).quantity());
    }

    @SuppressWarnings("unchecked")
    private static MethodDescriptor<Order, Order> bind(ProtoMapper mapper) {
        OrderService service = (request, responses) -> responses.onCompleted();
        return (MethodDescriptor<Order, Order>) mapper.createBindableService(service)
                .bindService()
                .getMethods()
                .iterator()
                .next()
                .getMethodDescriptor();
    }

    @GrpcService
    private interface OrderService {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void echo(Order request, StreamObserver<Order> responses);
    }

    @GrpcService
    private interface IncompleteService {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void echo(Incomplete request, StreamObserver<Order> responses);
    }

    @ProtoMessage
    private record Incomplete(@ProtoField(1) Customer customer, String missing) {
    }

    @ProtoMessage
    private record Customer(@ProtoField(1) String name) {
        private static final AtomicInteger CONSTRUCTIONS = new AtomicInteger();

        private Customer {
            CONSTRUCTIONS.incrementAndGet();
        }
    }

    @ProtoMessage
    @SuppressWarnings("ArrayRecordComponent")
    private record Order(
            @ProtoField(3) int quantity,
            @ProtoField(1) Customer customer,
            @ProtoField(4) List<String> tags,
            @ProtoField(2) int[] samples,
            @ProtoField(5) Map<String, Integer> counts,
            @ProtoField(6) @OneOf(name = "selection") String note,
            @ProtoField(7) @OneOf(name = "selection") Integer code,
            @ProtoUnknownFields UnknownFieldSet unknown
    ) {
        private static final AtomicInteger CONSTRUCTIONS = new AtomicInteger();

        @SuppressWarnings("UnusedMethod")
        private Order {
            CONSTRUCTIONS.incrementAndGet();
            if (quantity > 10) {
                throw new IllegalArgumentException("Quantity exceeds limit");
            }
            tags = tags == null ? null : List.copyOf(tags);
        }
    }
}
