package com.gerardnantel.grpc.test;

import com.gerardnantel.grpc.Any;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.ProtoUnknownFields;
import com.google.protobuf.UnknownFieldSet;

/**
 * Represents an older service's view of TestMessage. The service can edit the integer but knows nothing about the string and repeated
 * fields sent by the generated client.
 */
@ProtoMessage(url = "com.gerardnantel.TestMessage")
public class PartialMessage {
    @ProtoField(1)
    int number;

    @ProtoField(17)
    PartialMessage nested;

    @Any
    @ProtoField(18)
    PartialMessage payload;

    @ProtoUnknownFields
    private UnknownFieldSet unknownFields;

    UnknownFieldSet unknownFields() {
        return unknownFields;
    }
}
