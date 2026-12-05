package com.gerardnantel.grpc;

/**
 * Identifies the request and response streaming shape of a gRPC method.
 */
public enum MethodType {
    /** One request followed by one response. */
    UNARY,

    /** A stream of requests followed by one response. */
    CLIENT_STREAMING,

    /** One request followed by a stream of responses. */
    SERVER_STREAMING,

    /** Independent streams of requests and responses. */
    BIDI_STREAMING
}
