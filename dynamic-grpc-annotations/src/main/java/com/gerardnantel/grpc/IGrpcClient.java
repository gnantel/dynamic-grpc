package com.gerardnantel.grpc;

/**
 * Identifies dynamic clients through proxy layers that preserve interfaces but hide their targets. Client proxies implement this marker
 * automatically; application contracts declare {@link GrpcClient} or {@link GrpcService} without extending it.
 */
public interface IGrpcClient {
}
