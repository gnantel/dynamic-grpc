package com.gerardnantel.grpc.moduletest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertArrayEquals;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.ProtoConstructor;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.google.protobuf.ByteString;
import com.google.protobuf.CodedOutputStream;
import io.grpc.MethodDescriptor;
import io.grpc.stub.StreamObserver;
import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;

/** Exercises explicit scalar and nested-message constructors through the public named-module API. */
public class ProtoMapperExplicitConstructorTest {
    @Test
    public void constructsOnceAfterCompleteWireValidation() throws Exception {
        int constructionCountBeforeParse = Order.CONSTRUCTIONS.get();
        MethodDescriptor<Order, Order> method = bind(new ProtoMapper());
        Order order = method.parseRequest(orderBytes().newInput());

        assertEquals(constructionCountBeforeParse + 1, Order.CONSTRUCTIONS.get());
        assertEquals(new Customer("Alex"), order.customer);
        assertEquals("priority", order.label);
        assertEquals(4, order.quantity);
        assertTrue(order.enabled);
        assertArrayEquals(new byte[] {5, 6}, order.payload);

        Order copy = method.parseResponse(method.streamResponse(order));
        assertEquals(order.customer, copy.customer);
        assertEquals(order.label, copy.label);
        assertEquals(order.quantity, copy.quantity);
        assertEquals(order.enabled, copy.enabled);
        assertArrayEquals(order.payload, copy.payload);
    }

    private static ByteString orderBytes() throws IOException {
        var bytes = ByteString.newOutput();
        var output = CodedOutputStream.newInstance(bytes);
        output.writeString(2, "priority");
        output.writeInt32(3, 1);
        output.writeMessage(1, com.google.protobuf.StringValue.of("Alex"));
        output.writeBool(4, true);
        output.writeByteArray(5, new byte[] {5, 6});
        output.writeInt32(3, 4);
        output.flush();
        return bytes.toByteString();
    }

    @Test
    public void suppliesJavaDefaultsWithoutParameterNames() {
        Order order = bind(new ProtoMapper()).parseRequest(ByteString.EMPTY.newInput());

        assertNull(order.customer);
        assertNull(order.label);
        assertEquals(0, order.quantity);
        assertFalse(order.enabled);
        assertNull(order.payload);
    }

    @Test
    public void preparesConstructorMappingsForResponseOnlyTypes() throws Exception {
        MethodDescriptor<MutableRequest, ImmutableResponse> method = bindDirectional(new ProtoMapper());
        ImmutableResponse response = method.parseResponse(com.google.protobuf.Int32Value.of(7).toByteString().newInput());

        assertEquals(7, response.value);
    }

    @Test
    public void validatesMalformedInputBeforeConstructionAndReportsRejection() {
        MethodDescriptor<Order, Order> method = bind(new ProtoMapper());
        int orderBefore = Order.CONSTRUCTIONS.get();
        int customerBefore = Customer.CONSTRUCTIONS.get();

        assertThrows(IllegalStateException.class, () -> method.parseRequest(ByteString.copyFrom(new byte[] {10, 4}).newInput()));
        assertEquals(customerBefore, Customer.CONSTRUCTIONS.get());
        assertEquals(orderBefore, Order.CONSTRUCTIONS.get());

        assertThrows(
                IllegalStateException.class,
                () -> method.parseRequest(ByteString.copyFrom(new byte[] {0x1c, 0x01}).newInput())
        );
        assertEquals(orderBefore, Order.CONSTRUCTIONS.get());

        assertThrows(
                IllegalStateException.class,
                () -> method.parseRequest(ByteString.copyFrom(new byte[] {0x1e, 0x01}).newInput())
        );
        assertEquals(orderBefore, Order.CONSTRUCTIONS.get());

        assertThrows(
                IllegalStateException.class,
                () -> method.parseRequest(ByteString.copyFrom(new byte[] {0x1a, 0x01}).newInput())
        );
        assertThrows(
                IllegalStateException.class,
                () -> method.parseRequest(ByteString.copyFrom(new byte[] {0x1d, 0x01}).newInput())
        );
        assertThrows(IllegalStateException.class, () -> method.parseRequest(ByteString.copyFrom(new byte[] {0x1b}).newInput()));
        assertEquals(orderBefore, Order.CONSTRUCTIONS.get());

        var failure = assertThrows(
                IllegalStateException.class,
                () -> method.parseRequest(ByteString.copyFrom(new byte[] {24, 99}).newInput())
        );
        assertTrue(failure.getMessage(), failure.getMessage().contains(Order.class.getName()));
        assertEquals(orderBefore + 1, Order.CONSTRUCTIONS.get());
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

    @SuppressWarnings("unchecked")
    private static MethodDescriptor<MutableRequest, ImmutableResponse> bindDirectional(ProtoMapper mapper) {
        DirectionalService service = (request, responses) -> responses.onCompleted();
        return (MethodDescriptor<MutableRequest, ImmutableResponse>) mapper.createBindableService(service)
                .bindService()
                .getMethods()
                .iterator()
                .next()
                .getMethodDescriptor();
    }

    private interface Echo<Message> {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void echo(Message request, StreamObserver<Message> responses);
    }

    @GrpcService
    private interface OrderService extends Echo<Order> {
    }

    @GrpcService
    private interface DirectionalService {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void echo(MutableRequest request, StreamObserver<ImmutableResponse> responses);
    }

    @ProtoMessage
    private static final class MutableRequest {
        @ProtoField(1)
        @SuppressWarnings("UnusedVariable")
        private int value;
    }

    @ProtoMessage
    private static final class ImmutableResponse {
        @ProtoField(1)
        private final int value;

        @ProtoConstructor
        @SuppressWarnings("UnusedMethod")
        private ImmutableResponse(@ProtoField(1) int value) {
            this.value = value;
        }
    }

    @ProtoMessage
    private static final class Customer {
        private static final AtomicInteger CONSTRUCTIONS = new AtomicInteger();

        @ProtoField(1)
        private final String name;

        @ProtoConstructor
        private Customer(@ProtoField(1) String name) {
            this.name = name;
            CONSTRUCTIONS.incrementAndGet();
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Customer customer && Objects.equals(name, customer.name);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(name);
        }
    }

    @ProtoMessage
    private static final class Order {
        private static final AtomicInteger CONSTRUCTIONS = new AtomicInteger();

        @ProtoField(3)
        private final int quantity;
        @ProtoField(1)
        private final Customer customer;
        @ProtoField(4)
        private final boolean enabled;
        @ProtoField(2)
        private final String label;
        @ProtoField(5)
        private final byte[] payload;

        @ProtoConstructor
        @SuppressWarnings("UnusedMethod")
        private Order(
                @ProtoField(1) Customer customer,
                @ProtoField(4) boolean enabled,
                @ProtoField(3) int quantity,
                @ProtoField(2) String label,
                @ProtoField(5) byte[] payload
        ) {
            this.customer = customer;
            this.enabled = enabled;
            this.quantity = quantity;
            this.label = label;
            this.payload = payload;
            CONSTRUCTIONS.incrementAndGet();
            if (quantity > 10) {
                throw new IllegalArgumentException("Quantity exceeds limit");
            }
        }
    }
}
