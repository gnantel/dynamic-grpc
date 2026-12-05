package com.gerardnantel.grpc;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Selects zigzag protobuf {@code sint64} encoding for a {@code long} or {@link Long} value.
 *
 * <p>
 * Apply it to a mapped field, list element type, or map key or value type.
 */
@Target({ElementType.FIELD, ElementType.TYPE_USE})
@Retention(RetentionPolicy.RUNTIME)
public @interface SInt64 {
}
