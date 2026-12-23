package com.gerardnantel.grpc.moduletest;

import com.gerardnantel.grpc.GrpcMethod;
import io.grpc.stub.StreamObserver;

/** Shares an echo operation whose request and response types are fixed by the service contract rather than its implementation. */
interface SharedEcho<T> {
    @GrpcMethod(name = "Echo")
    void repeat(T request, StreamObserver<T> responses);
}
