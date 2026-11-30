package com.gerardnantel.grpc.message;

import static org.junit.Assert.assertSame;

import com.gerardnantel.grpc.test.ReflectedFieldAccess;
import org.junit.Test;

/**
 * Verifies shared message components created for plain-Java mapping.
 */
public class MessageConfigurationTest {
    @Test
    public void parserFactoryUsesProvidedRegistryForAnyValues() throws Exception {
        MessageParserRegistry registry = new MessageParserRegistry();
        MessageParserFactory parserFactory = new MessageConfiguration().messageParserFactory(registry);

        AnyAwareMessageFactory messageFactory = ReflectedFieldAccess.read(
                parserFactory,
                "messageFactory",
                AnyAwareMessageFactory.class
        );
        assertSame(registry, ReflectedFieldAccess.read(messageFactory, "messageParserRegistry", MessageParserRegistry.class));
    }
}
