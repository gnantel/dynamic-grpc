package com.gerardnantel.grpc;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Selects the constructor used to decode an immutable {@link ProtoMessage} class.
 *
 * <p>
 * Annotate exactly one constructor. Every parameter must use {@link ProtoField}, and every mapped field must have one matching parameter.
 * Parameter names are ignored. The mapper validates the complete wire message before invoking the constructor once.
 */
@Target(ElementType.CONSTRUCTOR)
@Retention(RetentionPolicy.RUNTIME)
public @interface ProtoConstructor {
}
