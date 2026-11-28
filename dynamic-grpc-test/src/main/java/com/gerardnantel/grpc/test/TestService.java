package com.gerardnantel.grpc.test;

import io.grpc.stub.StreamObserver;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;

@GrpcService(name = "com.gerardnantel.Test")
public class TestService {
    @GrpcMethod(name = "TestUnary")
    public void testUnary(TestMessage request, StreamObserver<TestMessage> responseObserver) {
        try {
            responseObserver.onNext(request);
            responseObserver.onCompleted();
        } catch (Throwable t) {
            responseObserver.onError(t);
        }
    }
}
