package com.gerardnantel.grpc.test;

import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;

/** Maps a generated client's Int32Value request to a plain Java input for the streaming service. */
@ProtoMessage(url = "google.protobuf.Int32Value")
public class StreamNumber {
    @ProtoField(1)
    int value;
}
