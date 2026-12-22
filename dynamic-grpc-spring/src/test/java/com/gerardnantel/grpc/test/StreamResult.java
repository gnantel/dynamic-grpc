package com.gerardnantel.grpc.test;

import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;

/** Uses a distinct response encoding so a reversed request and response mapping cannot pass by round trip. */
@ProtoMessage(url = "google.protobuf.StringValue")
public class StreamResult {
    @ProtoField(1)
    @SuppressWarnings("UnusedVariable")
    private String value;

    public StreamResult() {
    }

    StreamResult(int result) {
        value = Integer.toString(result);
    }
}
