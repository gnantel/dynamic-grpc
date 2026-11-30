package com.gerardnantel.grpc.message;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.gerardnantel.grpc.protobuf.Any;
import com.gerardnantel.grpc.test.ReflectedFieldAccess;
import org.junit.Test;

/**
 * Verifies successful typed access and rejection of mismatched types for decoded protobuf Any values.
 */
public class RegistryBackedAnyTest {
    private static final String TYPE_URL = "type.googleapis.com/example.Message";
    private static final byte[] RAW_BYTES = {1, 2, 3};

    @Test
    public void returnsValueWhenRequestedTypeMatches() throws Exception {
        TestValue value = new TestValue();
        Any any = createAny(value);

        assertSame(value, any.getValue(TestValue.class));
    }

    @SuppressWarnings("unchecked")
    private static Any createAny(Object value) throws Exception {
        MessageParserRegistry parserRegistry = mock(MessageParserRegistry.class);
        MessageParser<Object> parser = mock(MessageParser.class);
        when(parserRegistry.getForTypeUrl(TYPE_URL)).thenReturn(parser);
        when(parser.parseFrom(RAW_BYTES)).thenReturn(TestProtoMessageLite.create(value));

        Any any = new RegistryBackedAny(parserRegistry);
        ReflectedFieldAccess.write(any, "typeUrl", TYPE_URL);
        ReflectedFieldAccess.write(any, "rawBytes", RAW_BYTES);
        return any;
    }

    @Test(expected = ClassCastException.class)
    public void rejectsValueWhenRequestedTypeDiffers() throws Exception {
        Any any = createAny(new TestValue());

        any.getValue(String.class);
    }

    private static final class TestValue {
    }
}
