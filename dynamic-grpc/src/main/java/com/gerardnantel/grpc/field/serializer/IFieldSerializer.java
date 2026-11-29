package com.gerardnantel.grpc.field.serializer;

import com.google.protobuf.CodedOutputStream;
import java.io.IOException;

/**
 * Defines how a Java field is serialized to protobuf output.
 */
public interface IFieldSerializer {
    <MessageType> void serialize(MessageType message, CodedOutputStream output) throws IOException;

    <MessageType> int getSerializedSize(MessageType message);
}
