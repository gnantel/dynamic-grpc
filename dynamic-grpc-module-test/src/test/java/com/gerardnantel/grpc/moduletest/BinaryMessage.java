package com.gerardnantel.grpc.moduletest;

import com.gerardnantel.grpc.OneOf;
import com.gerardnantel.grpc.ProtoMessage;
import com.google.protobuf.ByteString;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Set;

/** Maps the same protobuf bytes type to different Java representations within one message. */
@ProtoMessage(url = "test.Binary")
public class BinaryMessage {
    ByteString content;
    ByteBuffer buffer;
    List<ByteString> chunks;
    ByteBuffer[] parts;
    Set<ByteString> uniqueChunks;

    @OneOf(name = "selection")
    ByteBuffer selectedBuffer;

    @OneOf(name = "selection")
    ByteString selectedContent;
}
