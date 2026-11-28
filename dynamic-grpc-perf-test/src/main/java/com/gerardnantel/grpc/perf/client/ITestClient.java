package com.gerardnantel.grpc.perf.client;

public interface ITestClient<T> {
    T testUnary(T request);
}
