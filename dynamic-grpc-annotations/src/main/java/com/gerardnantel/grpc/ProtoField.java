package com.gerardnantel.grpc;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Maps a Java field to a protobuf field number.
 *
 * <p>
 * The declaring class must be annotated with {@link ProtoMessage}. The number must be a valid positive protobuf field number and must match
 * the schema used by callers. An explicit number overrides name matching, even if the Java field name matches a different protobuf field.
 * Omit this annotation to infer a field number from a supplied schema.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ProtoField {
    /**
     * Returns the protobuf field number.
     *
     * @return protobuf field number
     */
    int value() default 0;
}
