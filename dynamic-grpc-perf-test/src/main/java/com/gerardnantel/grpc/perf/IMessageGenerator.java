package com.gerardnantel.grpc.perf;

/**
 * Defines how benchmark message instances are generated.
 */
public interface IMessageGenerator<T> {
    T generate() throws Exception;

    T[] generate(int numMessages) throws Exception;
}
