package com.gerardnantel.grpc;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a mapped field as a possible payload of a protobuf {@code Any} value.
 *
 * <p>
 * The field type must be a mapped message type. Multiple fields may use the same {@link ProtoField} number to represent the payload types
 * accepted at that location. Decoding selects the matching field by protobuf type URL. Before serialization, callers must keep at most one
 * alternative non-null; when several are populated, only one is written and the selection order is unspecified.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Any {
}
