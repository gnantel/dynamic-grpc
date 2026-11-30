package com.gerardnantel.grpc.perf;

import com.gerardnantel.grpc.test.generated.TestGrpc;
import com.gerardnantel.grpc.test.generated.TestMessage;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * Provides the generated gRPC service used as the performance baseline.
 */
@Service
@ConditionalOnProperty(value = "test.server", havingValue = "generated")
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
