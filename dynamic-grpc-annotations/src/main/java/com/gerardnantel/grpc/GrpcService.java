package com.gerardnantel.grpc;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declares a Java class or shared interface as a dynamically bound gRPC service.
 *
 * <p>
 * Place this annotation and {@link GrpcMethod} declarations either on the concrete class or on a single shared interface, never both. A
 * shared interface can inherit RPCs from parent interfaces. {@code ProtoMapper} binds the implementation at runtime.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface GrpcService {
    /**
     * Returns the fully qualified protobuf service name.
     *
     * <p>
     * An empty value uses the annotated class or interface's fully qualified name with its first character capitalized.
     *
     * @return configured protobuf service name
     */
    String name() default "";
}
