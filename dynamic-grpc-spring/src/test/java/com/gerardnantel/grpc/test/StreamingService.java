package com.gerardnantel.grpc.test;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;

/**
 * Exercises dynamic RPC binding with a single request, a single response, or two live streams. Each request observer owns its sum so
 * concurrent calls can share the service instance.
 */
public class StreamingService implements StreamingContract {
    @Override
    public void countDown(StreamNumber request, StreamObserver<StreamResult> responses) {
        if (request.value < 0) {
            responses.onError(Status.INVALID_ARGUMENT.withDescription("negative count").asRuntimeException());
            return;
        }
        for (int remaining = request.value; remaining > 0; remaining--) {
            responses.onNext(new StreamResult(remaining));
        }
        responses.onCompleted();
    }

    @Override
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

    @Override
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
