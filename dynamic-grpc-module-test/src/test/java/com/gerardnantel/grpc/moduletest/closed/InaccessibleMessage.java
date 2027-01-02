package com.gerardnantel.grpc.moduletest.closed;

import com.gerardnantel.grpc.ProtoConstructor;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;

/** Provides an exported test message whose package is not open for constructor access. */
@ProtoMessage
public final class InaccessibleMessage {
    @ProtoField(1)
    public final int value;

    @ProtoConstructor
    @SuppressWarnings("UnusedMethod")
    private InaccessibleMessage(@ProtoField(1) int value) {
        this.value = value;
    }
}
