package com.gerardnantel.grpc;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Associates a mapped field with a protobuf {@code oneof} group.
 *
 * <p>
 * Every member of the same group uses the same non-blank name. Members must have non-primitive Java types so an unset member can be
 * represented by {@code null}. Parsing one member clears the previously selected member. Callers must keep at most one member non-null
 * before serialization, which emits every non-null member.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OneOf {
    /**
     * Returns the protobuf {@code oneof} group name.
     *
     * @return non-blank group name
     */
    String name();
}
