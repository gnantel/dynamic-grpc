package com.gerardnantel.grpc.service;

import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.MoreExecutors;
import io.grpc.ClientCall;
import io.grpc.stub.ClientCalls;
import java.util.concurrent.CompletableFuture;

/**
 * Adapts gRPC's native unary result to a Java CompletableFuture. The native future arbitrates cancellation against the terminal gRPC
 * status. Cancelling it with interruption enabled stops the RPC before the direct callback completes the Java future and runs caller
 * continuations.
 */
final class UnaryFutureCall<Response> extends CompletableFuture<Response> implements FutureCallback<Response> {
    private volatile ListenableFuture<Response> pendingRpc;

    private UnaryFutureCall(ListenableFuture<Response> rpc) {
        pendingRpc = rpc;
    }

    static <Request, Response> CompletableFuture<Response> start(ClientCall<Request, Response> call, Request request) {
        var rpc = ClientCalls.futureUnaryCall(call, request);
        var result = new UnaryFutureCall<>(rpc);
        Futures.addCallback(rpc, result, MoreExecutors.directExecutor());
        return result;
    }

    @Override
    public boolean cancel(boolean mayInterruptIfRunning) {
        var rpc = pendingRpc;
        if (rpc == null || isDone()) {
            return isCancelled();
        }
        return rpc.cancel(true) || isCancelled();
    }

    @Override
    public void onSuccess(Response response) {
        pendingRpc = null;
        complete(response);
    }

    @Override
    public void onFailure(Throwable failure) {
        pendingRpc = null;
        completeExceptionally(failure);
    }
}
