package com.gerardnantel.grpc.field.reader;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.google.protobuf.CodedInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ReadOnlyBufferException;
import org.junit.Test;

/** Verifies that an input owner can reuse its storage without changing the decoded message. */
public class ByteBufferFieldReaderTest {
    @Test
    public void ownsReadOnlyBytesEvenWhenInputAliasingIsEnabled() throws IOException {
        byte[] encoded = {2, 41, 42};
        CodedInputStream input = CodedInputStream.newInstance(encoded);
        input.enableAliasing(true);

        ByteBuffer parsed = new ByteBufferFieldReader().read(input);
        encoded[1] = 0;

        assertEquals(ByteBuffer.wrap(new byte[] {41, 42}), parsed);
        assertThrows(ReadOnlyBufferException.class, () -> parsed.put(0, (byte) 0));
    }
}
