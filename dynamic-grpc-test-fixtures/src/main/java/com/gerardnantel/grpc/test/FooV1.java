package com.gerardnantel.grpc.test;

import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;

/**
 * Provides a version-one message fixture whose fields are accessed through reflection.
 */
@ProtoMessage(url = "com.gerardnantel.v1.Foo")
@SuppressWarnings("UnusedVariable")
public class FooV1 {
    @ProtoField(1)
    private Integer intField;

    @ProtoField(2)
    private String stringField;
}
