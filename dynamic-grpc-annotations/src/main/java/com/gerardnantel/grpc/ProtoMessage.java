package com.gerardnantel.grpc;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declares a Java class as a protobuf message that dynamic-grpc can parse and serialize.
 *
 * <p>
 * Ordinary classes require an accessible no-argument constructor for decoding. Records use the canonical constructor after all fields have
 * been parsed. Map every record component to a numbered field or the unknown-field target.
 *
 * <p>
 * Without a schema, use {@link ProtoField} to select numbered fields. With a schema, ordinary declared fields also match by exact name or
 * by the snake_case and camelCase convention. Explicit field numbers take precedence.
 *
 * <p>
 * Inference excludes static, synthetic, transient and {@code com.google.protobuf.UnknownFieldSet} fields. Mark Java-only state
 * {@code transient}. Missing or ambiguous names fail service binding.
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
