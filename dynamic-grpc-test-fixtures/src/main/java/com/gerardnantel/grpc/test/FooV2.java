package com.gerardnantel.grpc.test;

import com.gerardnantel.grpc.Fixed32;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;

/**
 * Provides a version-two message fixture whose fields are accessed through reflection.
 */
@ProtoMessage(url = "com.gerardnantel.v2.Foo")
@SuppressWarnings("UnusedVariable")
public class FooV2 {
    @ProtoField(1)
    @Fixed32
    private Integer intField;

    @ProtoField(2)
    private String stringField;
}
