package com.gerardnantel.grpc.service;

/** Identifies how the Java caller receives responses, independently of the protobuf RPC's streaming shape. */
enum CallStyle {
    OBSERVER,
    BLOCKING,
    FUTURE
}
