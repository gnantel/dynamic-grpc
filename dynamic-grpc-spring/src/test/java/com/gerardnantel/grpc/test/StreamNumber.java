package com.gerardnantel.grpc.test;

import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;

/** Maps a protobuf Int32Value to a plain Java request for streaming calls. */
@ProtoMessage(url = "google.protobuf.Int32Value")
public class StreamNumber {
    @ProtoField(1)
    int value;

    static StreamNumber number(int value) {
        var request = new StreamNumber();
        request.value = value;
        return request;
    }
}
