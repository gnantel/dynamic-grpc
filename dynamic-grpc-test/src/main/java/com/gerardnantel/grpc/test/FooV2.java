package com.gerardnantel.grpc.test;

import com.gerardnantel.grpc.Fixed32;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;

@ProtoMessage(url = "com.gerardnantel.v2.Foo")
public class FooV2 {
    @ProtoField(1)
    @Fixed32
    private Integer intField;

    @ProtoField(2)
    private String stringField;
}
