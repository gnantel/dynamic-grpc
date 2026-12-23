package com.gerardnantel.grpc.message;

import static org.junit.Assert.assertSame;

import com.gerardnantel.grpc.field.setter.FieldSetterFactory;
import com.gerardnantel.grpc.test.ReflectedFieldAccess;
import org.junit.Test;

/**
 * Verifies message parser factory wiring for plain-Java mapping.
 */
public class MessageParserFactoryTest {
    @Test
    public void parserFactoryUsesProvidedRegistryForAnyValues() throws Exception {
        MessageParserRegistry registry = new MessageParserRegistry();
        MessageParserFactory parserFactory = new MessageParserFactory(registry, new FieldSetterFactory());

        AnyAwareMessageFactory messageFactory = ReflectedFieldAccess.read(
                parserFactory,
                "messageFactory",
                AnyAwareMessageFactory.class
        );
        assertSame(registry, ReflectedFieldAccess.read(messageFactory, "messageParserRegistry", MessageParserRegistry.class));
    }
}
