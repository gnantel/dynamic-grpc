package com.gerardnantel.grpc;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declares a Java class as a protobuf message that dynamic-grpc can parse and serialize.
 *
 * <p>
 * Mapped classes require an accessible no-argument constructor. Their mapped fields are selected with {@link ProtoField}; private fields
 * are supported through reflection.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ProtoMessage {
    /**
     * Returns the protobuf type name used in type URLs.
     *
     * <p>
     * An empty value uses the fully qualified Java class name. A value without the {@code type.googleapis.com/} prefix receives that prefix
     * automatically.
     *
     * @return configured protobuf type name or type URL
     */
    String url() default "";

    /**
     * Returns the associated protobuf source declaration.
     *
     * <p>
     * This element is reserved for schema metadata and is not currently interpreted by the runtime.
     *
     * @return protobuf source declaration, or an empty string when unspecified
     */
    String proto() default "";
}
