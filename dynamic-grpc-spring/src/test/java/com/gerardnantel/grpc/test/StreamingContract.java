package com.gerardnantel.grpc.test;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.MethodType;
import io.grpc.stub.StreamObserver;

/** Declares the streaming RPCs seen by the generated client independently of the Spring service implementation. */
@GrpcService(name = "com.gerardnantel.Streaming")
interface StreamingContract {
    @GrpcMethod(type = MethodType.SERVER_STREAMING)
    void countDown(StreamNumber request, StreamObserver<StreamResult> responses);

    @GrpcMethod(type = MethodType.CLIENT_STREAMING)
    StreamObserver<StreamNumber> sum(StreamObserver<StreamResult> responses);

    @GrpcMethod(type = MethodType.BIDI_STREAMING)
    StreamObserver<StreamNumber> runningSum(StreamObserver<StreamResult> responses);
}
