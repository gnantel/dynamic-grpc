package com.gerardnantel.grpc.perf;

import com.gerardnantel.grpc.test.generated.TestGrpc;
import com.gerardnantel.grpc.test.generated.TestMessage;

/**
 * Provides the generated gRPC service used as the performance baseline.
 */
class GeneratedService extends TestGrpc.TestImplBase {
    @Override
    public void testUnary(TestMessage request, io.grpc.stub.StreamObserver<TestMessage> responseObserver) {
        try {
            responseObserver.onNext(request);
            responseObserver.onCompleted();
        } catch (Throwable t) {
            responseObserver.onError(t);
        }
    }
}
