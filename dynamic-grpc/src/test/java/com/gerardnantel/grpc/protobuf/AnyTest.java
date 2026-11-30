package com.gerardnantel.grpc.protobuf;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.gerardnantel.grpc.message.MessageParser;
import com.gerardnantel.grpc.message.MessageParserRegistry;
import com.gerardnantel.grpc.message.TestProtoMessageLite;
import com.gerardnantel.grpc.test.ReflectedFieldAccess;
import org.junit.Test;

/**
 * Verifies successful typed access and rejection of mismatched types for decoded protobuf Any values.
 */
public class AnyTest {
    private static final String TYPE_URL = "type.googleapis.com/example.Message";
    private static final byte[] RAW_BYTES = {1, 2, 3};

    @Test
    public void returnsValueWhenRequestedTypeMatches() throws Exception {
        TestValue value = new TestValue();
        Any any = createAny(value);

        assertSame(value, any.getValue(TestValue.class));
    }

    @Test(expected = ClassCastException.class)
    public void rejectsValueWhenRequestedTypeDiffers() throws Exception {
        Any any = createAny(new TestValue());

        any.getValue(String.class);
    }

    @SuppressWarnings("unchecked")
    private static Any createAny(Object value) throws Exception {
        MessageParserRegistry parserRegistry = mock(MessageParserRegistry.class);
        MessageParser<Object> parser = mock(MessageParser.class);
        when(parserRegistry.getForTypeUrl(TYPE_URL)).thenReturn(parser);
        when(parser.parseFrom(RAW_BYTES)).thenReturn(TestProtoMessageLite.create(value));

        Any any = new Any();
        ReflectedFieldAccess.write(any, "typeUrl", TYPE_URL);
        ReflectedFieldAccess.write(any, "rawBytes", RAW_BYTES);
        ReflectedFieldAccess.write(any, "messageParserRegistry", parserRegistry);
        return any;
    }

    private static final class TestValue {
    }
}
