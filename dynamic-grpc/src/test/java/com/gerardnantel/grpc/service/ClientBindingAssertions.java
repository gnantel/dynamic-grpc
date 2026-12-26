package com.gerardnantel.grpc.service;

import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;

import com.gerardnantel.grpc.mapper.ProtoMapper;
import io.grpc.Channel;

/** Verifies that invalid client declarations fail with a useful diagnostic before contacting the channel. */
final class ClientBindingAssertions {
    private ClientBindingAssertions() {
    }

    static void assertRejected(ProtoMapper mapper, Channel channel, Class<?> contract, String detail) {
        var failure = assertThrows(IllegalArgumentException.class, () -> mapper.createClient(contract, channel));
        assertTrue(failure.getMessage(), failure.getMessage().contains(detail));
        verifyNoInteractions(channel);
    }
}
