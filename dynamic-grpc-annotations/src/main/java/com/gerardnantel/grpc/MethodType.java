package com.gerardnantel.grpc;

/**
 * Identifies the request and response streaming shape of a gRPC method.
 */
public enum MethodType {
    UNARY,
    CLIENT_STREAMING,
    SERVER_STREAMING,
    BIDI_STREAMING
}
