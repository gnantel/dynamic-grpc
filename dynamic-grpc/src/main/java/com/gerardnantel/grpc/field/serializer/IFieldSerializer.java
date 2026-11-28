package com.gerardnantel.grpc.field.serializer;

import java.io.IOException;

import com.google.protobuf.CodedOutputStream;

public interface IFieldSerializer {
    <MessageType> void serialize(MessageType message, CodedOutputStream output) throws IOException;

    <MessageType> int getSerializedSize(MessageType message);
}
