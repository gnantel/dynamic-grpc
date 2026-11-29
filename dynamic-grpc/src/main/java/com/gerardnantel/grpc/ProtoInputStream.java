package com.gerardnantel.grpc;

import com.gerardnantel.grpc.message.MessageWriter;
import com.google.common.io.ByteStreams;
import com.google.protobuf.CodedOutputStream;
import io.grpc.Drainable;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import javax.annotation.Nonnull;

/**
 * Variation on the protobuf-lite ProtoInputStream implementation.  An input stream that supports
 * reading protobufs and draining protobufs to another OutputStream.
 *
 * @param <MessageType> the type of message the protobufs represent
 */
public class ProtoInputStream<MessageType> extends InputStream implements Drainable /*, KnownLength*/ {
    // ProtoInputStream is first initialized with a *message*. *partial* is initially null.
    // Once there has been a read operation on this stream, *message* is serialized to *partial*
    private final MessageWriter<MessageType> writer;
    private final MessageType message;

    private final int serializedSize;

    private ByteArrayInputStream partial;

    public ProtoInputStream(MessageWriter<MessageType> writer, MessageType message) {
        this.writer = writer;
        this.message = message;
        serializedSize = writer.getSerializedSize(message);
    }

    @Override
    public int read() {
        if (serializedSize == 0) {
            return -1;
        }
        if (partial == null) {
            partial = new ByteArrayInputStream(toByteArray());
        }
        return partial.read();
    }

    private byte[] toByteArray() {
        try {
            final byte[] result = new byte[serializedSize];
            final CodedOutputStream output = CodedOutputStream.newInstance(result);
            writer.write(message, output);
            output.checkNoSpaceLeft();
            return result;
        } catch (IOException e) {
            // TODO:
            //            throw new RuntimeException(getSerializingExceptionMessage("byte array"), e);
            throw new IllegalStateException(e);
        }
    }

    @Override
    public int read(@Nonnull byte[] b, int off, int len) throws IOException {
        if (serializedSize == 0) {
            return -1;
        }
        if (len >= serializedSize) {
            // This is the only case that is zero-copy.
            CodedOutputStream stream = CodedOutputStream.newInstance(b, off, serializedSize);
            writer.write(message, stream);
            stream.flush();
            stream.checkNoSpaceLeft();

            return serializedSize;
        }

        if (partial == null) {
            partial = new ByteArrayInputStream(toByteArray());
        }
        return partial.read(b, off, len);
    }

    @Override
    public int available() {
        return serializedSize;
    }

    @Override
    @SuppressWarnings("UnstableApiUsage")
    public int drainTo(OutputStream target) throws IOException {
        if (serializedSize == 0) {
            return 0;
        }

        if (partial != null) {
            return (int) ByteStreams.copy(partial, target);
        }

        int bufferSize = serializedSize > CodedOutputStream.DEFAULT_BUFFER_SIZE
                ? CodedOutputStream.DEFAULT_BUFFER_SIZE
                : serializedSize;
        final CodedOutputStream codedOutput = CodedOutputStream.newInstance(target, bufferSize);
        writer.write(message, codedOutput);
        codedOutput.flush();
        return serializedSize;
    }
}
