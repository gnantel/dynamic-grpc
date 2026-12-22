package com.gerardnantel.grpc.test;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.MethodType;
import io.grpc.stub.StreamObserver;

/**
 * Exercises dynamic RPC binding with a single request, a single response, or two live streams. Each request observer owns its sum so
 * concurrent calls can share the service instance.
 */
@GrpcService(name = "com.gerardnantel.Streaming")
public class StreamingService {
    @GrpcMethod(type = MethodType.SERVER_STREAMING)
    public void countDown(StreamNumber request, StreamObserver<StreamResult> responses) {
        for (int remaining = request.value; remaining > 0; remaining--) {
            responses.onNext(new StreamResult(remaining));
        }
        responses.onCompleted();
    }

    @GrpcMethod(type = MethodType.CLIENT_STREAMING)
    public StreamObserver<StreamNumber> sum(StreamObserver<StreamResult> responses) {
        return new StreamObserver<>() {
            private int total;

            @Override
            public void onNext(StreamNumber request) {
                total += request.value;
            }

            @Override
            public void onError(Throwable error) {
                responses.onError(error);
            }

            @Override
            public void onCompleted() {
                responses.onNext(new StreamResult(total));
                responses.onCompleted();
            }
        };
    }

    @GrpcMethod(type = MethodType.BIDI_STREAMING)
    public StreamObserver<StreamNumber> runningSum(StreamObserver<StreamResult> responses) {
        return new StreamObserver<>() {
            private int total;

            @Override
            public void onNext(StreamNumber request) {
                total += request.value;
                responses.onNext(new StreamResult(total));
            }

            @Override
            public void onError(Throwable error) {
                responses.onError(error);
            }

            @Override
            public void onCompleted() {
                responses.onCompleted();
            }
        };
    }
}
