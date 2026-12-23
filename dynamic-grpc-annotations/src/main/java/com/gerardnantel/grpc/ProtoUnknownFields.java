package com.gerardnantel.grpc;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Preserves unmapped protobuf fields when a Java message is decoded, edited and serialized again.
 *
 * <p>
 * Annotate at most one writable instance field of type {@code com.google.protobuf.UnknownFieldSet} per message. Do not combine it with
 * {@link ProtoField}: it has no field number of its own. Parsing assigns an empty set when there are no unknown fields. A null or empty set
 * writes nothing.
 *
 * <p>
 * Preservation applies only to this message, not to its nested messages or an enclosing {@link Any} envelope. Field values are preserved,
 * not the original byte order.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ProtoUnknownFields {
}
