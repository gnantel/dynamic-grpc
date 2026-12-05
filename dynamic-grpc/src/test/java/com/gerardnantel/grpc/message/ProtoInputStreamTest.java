package com.gerardnantel.grpc.message;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.protobuf.CodedOutputStream;
import org.junit.Test;

/**
 * Verifies protobuf stream reads advance to end-of-stream for direct and partial buffers.
 */
public class ProtoInputStreamTest {
    private static final byte[] PAYLOAD = {1, 2, 3};

    @Test
    public void reachesEndAfterDirectBufferRead() throws Exception {
        ProtoInputStream<Object> input = createInput();
        byte[] buffer = new byte[PAYLOAD.length];

        assertEquals(0, input.read(buffer, 0, 0));
        assertEquals(PAYLOAD.length, input.read(buffer, 0, buffer.length));
        assertArrayEquals(PAYLOAD, buffer);
        assertEquals(0, input.available());
        assertEquals(-1, input.read(buffer, 0, buffer.length));
    }

    @SuppressWarnings("unchecked")
    private ProtoInputStream<Object> createInput() throws Exception {
        Object message = new Object();
        MessageWriter<Object> writer = mock(MessageWriter.class);
        when(writer.getSerializedSize(message)).thenReturn(PAYLOAD.length);
        doAnswer(invocation -> {
            CodedOutputStream output = invocation.getArgument(1);
            output.writeRawBytes(PAYLOAD);
            return null;
        }).when(writer).write(same(message), any(CodedOutputStream.class));
        return new ProtoInputStream<>(writer, message);
    }

    @Test
    public void tracksRemainingBytesAcrossPartialReads() throws Exception {
        ProtoInputStream<Object> input = createInput();
        byte[] buffer = new byte[PAYLOAD.length];

        assertEquals(2, input.read(buffer, 0, 2));
        assertEquals(1, input.available());
        assertEquals(1, input.read(buffer, 2, 1));
        assertArrayEquals(PAYLOAD, buffer);
        assertEquals(-1, input.read());
    }

    @Test(expected = NullPointerException.class)
    public void rejectsNullBufferForZeroLengthRead() throws Exception {
        createInput().read(null, 0, 0);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void rejectsInvalidOffsetForZeroLengthRead() throws Exception {
        createInput().read(new byte[1], 2, 0);
    }
}
