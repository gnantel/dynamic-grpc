package com.gerardnantel.grpc;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declares a Java class as a dynamically bound gRPC service.
 *
 * <p>
 * Methods exposed by the service are annotated with {@link GrpcMethod}. The class does not need to implement a generated gRPC base class or
 * {@code BindableService}; {@code ProtoMapper} creates that adapter at runtime.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface GrpcService {
    /**
     * Returns the fully qualified protobuf service name.
     *
     * <p>
     * An empty value uses the fully qualified Java class name with its first character capitalized.
     *
     * @return configured protobuf service name
     */
    String name() default "";
}
