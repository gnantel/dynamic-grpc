package com.gerardnantel.grpc.perf;

import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import com.gerardnantel.grpc.test.generated.TestGrpc;
import com.gerardnantel.grpc.test.generated.TestMessage;

@GrpcService
@ConditionalOnProperty(value = "test.server", havingValue = "generated")
public class GeneratedService extends TestGrpc.TestImplBase {
    @Override
    public void testUnary(TestMessage request,
                          io.grpc.stub.StreamObserver<TestMessage> responseObserver) {
        try {
            responseObserver.onNext(request);
            responseObserver.onCompleted();
        } catch (Throwable t) {
            responseObserver.onError(t);
        }
    }
}
