package com.gerardnantel.grpc.perf;

import com.google.common.io.ByteStreams;
import java.io.InputStream;

/** Loads and caches the serialized benchmark message from its classpath resource. */
class MessageProvider {
    private static final String packageResourcePath = MessageProvider.class.getPackage()
            .getName()
            .replace(".", "/");
    private static final byte[] messageBytes = getMessageBytes(packageResourcePath + "/message1.proto");

    static byte[] getMessageBytes() {
        return messageBytes;
    }

    @SuppressWarnings("UnstableApiUsage")
    private static byte[] getMessageBytes(String messageResource) {
        try {
            InputStream input = MessageProvider.class.getClassLoader()
                    .getResourceAsStream(messageResource);
            if (input != null) {
                return ByteStreams.toByteArray(input);
            }
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        return null;
    }
}
