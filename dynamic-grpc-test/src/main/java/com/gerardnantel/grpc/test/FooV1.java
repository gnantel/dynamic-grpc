package com.gerardnantel.grpc.test;

import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;

@ProtoMessage(url = "com.gerardnantel.v1.Foo")
public class FooV1 {
    @ProtoField(1)
    private Integer intField;

    @ProtoField(2)
    private String stringField;
}
