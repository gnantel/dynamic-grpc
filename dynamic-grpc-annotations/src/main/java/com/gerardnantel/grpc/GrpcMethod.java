package com.gerardnantel.grpc;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declares a Java method as a dynamically bound gRPC method.
 *
 * <p>
 * Observer-based unary and server-streaming methods accept a request followed by a response observer and return {@code void}.
 * Client-streaming and bidirectional-streaming methods accept a response observer and return a request observer. Request and response types
 * must be mapped protobuf messages.
 *
 * <p>
 * Independent {@link GrpcClient} interfaces may instead take a single request and return the response directly or in a
 * {@link java.util.concurrent.CompletableFuture} for unary calls, or an {@link java.util.Iterator} for blocking server streams.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface GrpcMethod {
    /**
     * Returns the protobuf method name.
     *
     * <p>
     * An empty value uses the Java method name with its first character capitalized.
     *
     * @return configured protobuf method name
     */
    String name() default "";

    /**
     * Returns the RPC streaming shape.
     *
     * @return method type
     */
    MethodType type() default MethodType.UNARY;
}
