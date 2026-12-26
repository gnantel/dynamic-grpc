package com.gerardnantel.grpc.message;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.google.protobuf.ByteString;
import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.DescriptorProtos.MethodDescriptorProto;
import com.google.protobuf.DescriptorProtos.ServiceDescriptorProto;
import com.google.protobuf.Descriptors.FileDescriptor;
import com.google.protobuf.Int32Value;
import io.grpc.ManagedChannelBuilder;
import io.grpc.MethodDescriptor;
import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;
import java.io.IOException;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.Test;

/** Verifies declaration-specific storage on both sides of an RPC and key defaults for incomplete wire entries. */
public class CollectionStorageTest {
    @Test
    public void roundTripsSortedMapsAndLinkedListsWithAndWithoutSchema() throws Exception {
        roundTrip(new ProtoMapper());
        roundTrip(new ProtoMapper(schema()));
    }

    private static void roundTrip(ProtoMapper mapper) throws Exception {
        Echo service = (request, responses) -> {
            request.names.add(request.values.firstKey());
            responses.onNext(request);
            responses.onCompleted();
        };
        var server = ServerBuilder.forPort(0).addService(mapper.createBindableService(service)).build().start();
        var channel = ManagedChannelBuilder.forAddress("localhost", server.getPort()).usePlaintext().build();
        try {
            Echo client = mapper.createClient(Echo.class, channel);
            var result = new Result();
            client.call(request(), result);
            Values reply = result.get(5, TimeUnit.SECONDS);
            assertEquals(List.of("x", "x", "a"), reply.names);
            assertEquals(List.of("a", "b"), List.copyOf(reply.values.keySet()));
            assertEquals("second", reply.values.get("b"));
        } finally {
            channel.shutdownNow();
            server.shutdownNow();
        }
    }

    @SuppressWarnings("JdkObsolete")
    private static Values request() {
        var request = new Values();
        request.names = new LinkedList<>(List.of("x", "x"));
        request.values = new TreeMap<>(Comparator.reverseOrder());
        request.values.put("b", "second");
        request.values.put("a", "first");
        return request;
    }

    private static ProtoSchema schema() throws Exception {
        var file = MessageSchemaCollectionFixture.collectionFile("Values")
                .toBuilder()
                .addService(
                        ServiceDescriptorProto.newBuilder()
                                .setName("Echo")
                                .addMethod(
                                        MethodDescriptorProto.newBuilder()
                                                .setName("Call")
                                                .setInputType(".example.Values")
                                                .setOutputType(".example.Values")
                                )
                );
        return ProtoSchema.from(FileDescriptor.buildFrom(file.build(), new FileDescriptor[0]));
    }

    @Test
    public void preservesComparatorAndIdentityAndUsesWireDefaultsForMissingKeys() throws IOException {
        MapService service = (request, responses) -> responses.onCompleted();
        var method = descriptor(service);
        Maps parsed = method.parseRequest(entries().newInput());

        assertEquals(List.of("b", "a", ""), List.copyOf(parsed.descending.keySet()));
        assertEquals(List.of("b", "a", ""), List.copyOf(parsed.insertion.keySet()));
        assertEquals(List.of("", "a", "b"), List.copyOf(parsed.sorted.keySet()));
        assertEquals(9, parsed.descending.get("").intValue());
        assertEquals(8, parsed.insertion.get("b").intValue());
        assertSame(parsed.original, parsed.initialized);
        assertEquals(List.of("b", "a", ""), List.copyOf(parsed.initialized.keySet()));
        assertEquals(Map.of(0, 9), parsed.integerKeys);
        assertEquals(Map.of(0L, 9), parsed.longKeys);
        assertEquals(Map.of(false, 9), parsed.booleanKeys);
    }

    @SuppressWarnings("unchecked")
    private static MethodDescriptor<Maps, Maps> descriptor(MapService service) {
        return (MethodDescriptor<Maps, Maps>) new ProtoMapper().createBindableService(service)
                .bindService()
                .getMethods()
                .iterator()
                .next()
                .getMethodDescriptor();
    }

    private static ByteString entries() throws IOException {
        var bytes = ByteString.newOutput();
        var output = CodedOutputStream.newInstance(bytes);
        for (int field = 1; field <= 4; field++) {
            output.writeBytes(field, entry("b", 1));
            output.writeBytes(field, entry("a", 2));
            output.writeBytes(field, entry("b", 8));
        }
        for (int field = 1; field <= 7; field++) {
            output.writeBytes(field, entry(null, 9));
        }
        output.flush();
        return bytes.toByteString();
    }

    private static ByteString entry(String key, int value) throws IOException {
        var bytes = ByteString.newOutput();
        var output = CodedOutputStream.newInstance(bytes);
        if (key != null) {
            output.writeString(1, key);
        }
        output.writeInt32(2, value);
        output.flush();
        return bytes.toByteString();
    }

    @Test
    @SuppressWarnings("unchecked")
    public void usesResolvedStorageRatherThanErasedFieldTypes() throws IOException {
        GenericService service = (request, responses) -> responses.onCompleted();
        var descriptor = new ProtoMapper().createBindableService(service)
                .bindService()
                .getMethods()
                .iterator()
                .next()
                .getMethodDescriptor();
        var method = (MethodDescriptor<GenericValues<LinkedList<String>, SortedMap<String, Integer>>, ?>) descriptor;
        var bytes = ByteString.newOutput();
        var output = CodedOutputStream.newInstance(bytes);
        output.writeString(1, "name");
        output.writeBytes(2, entry(null, 7));
        output.flush();
        var parsed = method.parseRequest(bytes.toByteString().newInput());
        assertEquals("name", parsed.names.getFirst());
        assertEquals("", parsed.values.firstKey());
        assertEquals(7, parsed.values.get("").intValue());
    }

    @Test
    public void rejectsNonProtobufSortedKeysBeforeDecoding() {
        InvalidService service = (request, responses) -> responses.onCompleted();
        var failure = assertThrows(IllegalArgumentException.class, () -> new ProtoMapper().createBindableService(service));
        assertTrue(failure.getMessage(), failure.getMessage().contains("sorted map key"));
    }

    @GrpcService(name = "example.Echo")
    private interface Echo {
        @GrpcMethod
        void call(Values request, StreamObserver<Values> responses);
    }

    @ProtoMessage(url = "example.Values")
    public static class Values {
        @ProtoField(1)
        LinkedList<String> names;
        @ProtoField(2)
        SortedMap<String, String> values;
    }

    private static final class Result extends CompletableFuture<Values> implements StreamObserver<Values> {
        @Override
        public void onNext(Values value) {
            complete(value);
        }

        @Override
        public void onError(Throwable error) {
            completeExceptionally(error);
        }

        @Override
        public void onCompleted() {
        }
    }

    @GrpcService
    private interface MapService {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void call(Maps request, StreamObserver<Maps> responses);
    }

    @ProtoMessage
    public static class Maps {
        private final TreeMap<String, Integer> original = new TreeMap<>(Comparator.reverseOrder());
        @ProtoField(1)
        NavigableMap<String, Integer> descending = Collections
                .unmodifiableNavigableMap(new TreeMap<String, Integer>(Comparator.reverseOrder()));
        @ProtoField(2)
        LinkedHashMap<String, Integer> insertion;
        @ProtoField(3)
        TreeMap<String, Integer> sorted;
        @ProtoField(4)
        SortedMap<String, Integer> initialized = original;
        @ProtoField(5)
        SortedMap<Integer, Integer> integerKeys;
        @ProtoField(6)
        SortedMap<Long, Integer> longKeys;
        @ProtoField(7)
        SortedMap<Boolean, Integer> booleanKeys;
    }

    @GrpcService
    private interface GenericService {
        @GrpcMethod
        @SuppressWarnings({"UnusedMethod", "NonApiType"})
        void call(GenericValues<LinkedList<String>, SortedMap<String, Integer>> request, StreamObserver<Values> responses);
    }

    @ProtoMessage
    public static class GenericValues<L extends List<String>, M extends Map<String, Integer>> {
        @ProtoField(1)
        L names;
        @ProtoField(2)
        M values;
    }

    @GrpcService
    private interface InvalidService {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void call(InvalidKeys request, StreamObserver<Values> responses);
    }

    @ProtoMessage
    public static class InvalidKeys {
        @ProtoField(1)
        SortedMap<byte[], Integer> entries;
    }
}
