package com.gerardnantel.grpc.moduletest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.google.protobuf.ByteString;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.Descriptors.Descriptor;
import com.google.protobuf.Descriptors.FileDescriptor;
import com.google.protobuf.DynamicMessage;
import com.google.protobuf.TextFormat;
import io.grpc.MethodDescriptor;
import io.grpc.stub.StreamObserver;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/** Checks binary mappings against protobuf's own parser, including the distinction between empty values and absent fields. */
public class ProtoMapperBinaryTest {
    private Descriptor descriptor;
    private MethodDescriptor<BinaryMessage, BinaryMessage> method;

    @Before
    @SuppressWarnings("unchecked")
    public void bindBinaryService() throws Exception {
        FileDescriptor file = binarySchema();
        descriptor = file.findMessageTypeByName("Binary");
        var service = new ProtoMapper(ProtoSchema.from(file)).createBindableService(new BinaryService());
        method = (MethodDescriptor<BinaryMessage, BinaryMessage>) service.bindService()
                .getMethods()
                .iterator()
                .next()
                .getMethodDescriptor();
    }

    private static FileDescriptor binarySchema() throws Exception {
        FileDescriptorProto.Builder file = FileDescriptorProto.newBuilder();
        TextFormat.merge("""
                name: "binary.proto"
                package: "test"
                syntax: "proto2"
                message_type {
                  name: "Binary"
                  field { name: "content" number: 1 type: TYPE_BYTES default_value: "" }
                  field { name: "buffer" number: 2 type: TYPE_BYTES default_value: "" }
                  field { name: "chunks" number: 3 type: TYPE_BYTES label: LABEL_REPEATED }
                  field { name: "parts" number: 4 type: TYPE_BYTES label: LABEL_REPEATED }
                  oneof_decl { name: "selection" }
                  field { name: "selected_buffer" number: 5 type: TYPE_BYTES oneof_index: 0 }
                  field { name: "selected_content" number: 6 type: TYPE_BYTES oneof_index: 0 }
                  field { name: "unique_chunks" number: 7 type: TYPE_BYTES label: LABEL_REPEATED }
                }
                service {
                  name: "BinaryService"
                  method { name: "Echo" input_type: ".test.Binary" output_type: ".test.Binary" }
                }
                """, file);
        return FileDescriptor.buildFrom(file.build(), new FileDescriptor[0]);
    }

    @Test
    public void roundTripsSingularAndRepeatedBytes() throws Exception {
        DynamicMessage request = binaryMessage("content: 'abc' buffer: 'xyz' chunks: ['a', ''] parts: ['', 'b']");
        BinaryMessage parsed = method.parseRequest(request.toByteString().newInput());

        assertEquals(ByteString.copyFromUtf8("abc"), parsed.content);
        assertEquals(ByteString.copyFromUtf8("xyz").asReadOnlyByteBuffer(), parsed.buffer);
        assertTrue(parsed.buffer.isReadOnly());
        assertEquals(List.of(ByteString.copyFromUtf8("a"), ByteString.EMPTY), parsed.chunks);
        assertTrue(parsed.parts[0].isReadOnly());
        assertEquals(request, serialize(parsed));
    }

    private DynamicMessage binaryMessage(String text) throws IOException {
        var builder = DynamicMessage.newBuilder(descriptor);
        TextFormat.merge(text, builder);
        return builder.build();
    }

    private DynamicMessage serialize(BinaryMessage message) throws IOException {
        return DynamicMessage.parseFrom(descriptor, method.streamResponse(message));
    }

    @Test
    public void byteStringSetsDeduplicateByContentInWireOrder() throws Exception {
        DynamicMessage request = binaryMessage("unique_chunks: ['b', 'a', 'b']");
        BinaryMessage parsed = method.parseRequest(request.toByteString().newInput());

        assertEquals(List.of(ByteString.copyFromUtf8("b"), ByteString.copyFromUtf8("a")), List.copyOf(parsed.uniqueChunks));
        assertEquals(binaryMessage("unique_chunks: ['b', 'a']"), serialize(parsed));
    }

    @Test
    public void omitsEmptyScalarsButPreservesEmptyOneOfSelections() throws Exception {
        var message = method.parseRequest(ByteString.EMPTY.newInput());
        assertNull(message.content);
        assertNull(message.buffer);
        message.content = ByteString.EMPTY;
        message.buffer = ByteBuffer.wrap(new byte[] {1}).position(1);
        assertEquals(binaryMessage(""), serialize(message));

        message.selectedBuffer = message.buffer;
        assertEquals(binaryMessage("selected_buffer: ''"), serialize(message));
        message.selectedBuffer = null;
        message.selectedContent = ByteString.EMPTY;
        assertEquals(binaryMessage("selected_content: ''"), serialize(message));
    }

    @Test
    public void writesOnlyTheSelectedRangeOfDirectAndSlicedBuffers() throws Exception {
        ByteBuffer direct = ByteBuffer.allocateDirect(5).put(new byte[] {0, 1, 2, 3, 4});
        direct.position(1).mark().position(2).limit(4);
        ByteBuffer slice = ByteBuffer.wrap(new byte[] {9, 8, 7, 6}, 1, 3).slice().asReadOnlyBuffer();
        slice.position(1).limit(2);
        BinaryMessage message = new BinaryMessage();
        message.buffer = direct;
        message.parts = new ByteBuffer[] {slice};

        assertEquals(binaryMessage("buffer: '\\002\\003' parts: '\\007'"), serialize(message));
        assertEquals(2, direct.position());
        assertEquals(4, direct.limit());
        assertEquals(1, direct.reset().position());
        assertEquals(1, slice.position());
        assertEquals(2, slice.limit());
    }

    @GrpcService(name = "test.BinaryService")
    private static class BinaryService {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void echo(BinaryMessage request, StreamObserver<BinaryMessage> responses) {
            responses.onNext(request);
            responses.onCompleted();
        }
    }
}
