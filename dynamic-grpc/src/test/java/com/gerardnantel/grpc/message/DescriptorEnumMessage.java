package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.ProtoEnumName;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;

/**
 * Provides the Java enum mapping used by descriptor schema validation tests.
 */
@ProtoMessage(url = "example.DescriptorEnumMessage")
@SuppressWarnings("UnusedVariable")
final class DescriptorEnumMessage {
    @ProtoField(1)
    private MappedStatus status;

    // Java declaration order intentionally differs from protobuf descriptor order.
    private enum MappedStatus {
        SECOND,
        FIRST,
        @ProtoEnumName("THIRD_PROTO")
        THIRD
    }
}
