package com.gerardnantel.grpc.perf;

public interface IMessageGenerator<T> {
    T generate() throws Exception;

    T[] generate(int numMessages) throws Exception;
}
