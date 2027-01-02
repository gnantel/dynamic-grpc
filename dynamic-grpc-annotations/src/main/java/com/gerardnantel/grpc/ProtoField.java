package com.gerardnantel.grpc;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Maps a Java field or {@link ProtoConstructor} parameter to a protobuf field number.
 *
 * <p>
 * The declaring class must be annotated with {@link ProtoMessage}. A constructor parameter selects the existing mapped field with the same
 * number; fields remain the source used for serialization. The number must be a valid positive protobuf field number and must match the
 * schema used by callers. An explicit field number overrides name matching, even if the Java field name matches a different protobuf field.
 * Omit this annotation from a field to infer its number from a supplied schema.
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ProtoField {
    /**
     * Returns the protobuf field number.
     *
     * @return protobuf field number
     */
    int value() default 0;
}
