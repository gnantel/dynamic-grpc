package com.gerardnantel.grpc;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Maps a Java enum constant to a differently named protobuf enum value.
 *
 * <p>
 * Constants whose Java and protobuf names match require no annotation. The value must name an enum value in the protobuf descriptor for
 * every field that uses the annotated Java enum.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ProtoEnumName {
    /**
     * Returns the protobuf enum value name.
     *
     * @return protobuf enum value name
     */
    String value();
}
