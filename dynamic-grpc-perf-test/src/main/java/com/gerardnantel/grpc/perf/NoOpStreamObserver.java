package com.gerardnantel.grpc.perf;

import io.grpc.stub.StreamObserver;

/**
 * Discards gRPC stream callbacks during server-side performance measurements.
 */
public class NoOpStreamObserver<T> implements StreamObserver<T> {
    @Override
    public void onNext(T value) {
    }

    @Override
    public void onError(Throwable t) {
    }

    @Override
    public void onCompleted() {
    }
}
