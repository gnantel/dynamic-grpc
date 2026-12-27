package com.gerardnantel.grpc;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Associates a mapped field with a protobuf {@code oneof} group.
 *
 * <p>
 * With a protobuf schema the mapper infers membership in real oneof groups, even for explicitly numbered fields. An explicit name must
 * match the descriptor. Without a schema, annotate every member with the same non-blank group name.
 *
 * <p>
 * Members must have non-primitive Java types so an unset member can be represented by {@code null}. Parsing one member clears the
 * previously selected member. Callers must keep at most one member non-null before serialization, which emits every non-null member.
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
