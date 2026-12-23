package com.gerardnantel.grpc;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declares a client interface independently of any server implementation. Only the RPCs used by this client need a {@link GrpcMethod}
 * declaration. Use {@link GrpcService} instead when sharing the interface with a server.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface GrpcClient {
    /**
     * Returns the fully qualified protobuf service name, defaulting to the fully qualified interface name with its first character
     * capitalized.
     *
     * @return configured protobuf service name
     */
    String name() default "";
}
