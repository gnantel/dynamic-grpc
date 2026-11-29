package com.gerardnantel.grpc.perf.client;

/**
 * Defines the unary client operation exercised by the performance harness.
 */
public interface ITestClient<T> {
    T testUnary(T request);
}
