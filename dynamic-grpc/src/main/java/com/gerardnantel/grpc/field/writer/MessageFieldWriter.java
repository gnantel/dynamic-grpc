package com.gerardnantel.grpc.field.writer;

import com.gerardnantel.grpc.message.MessageWriter;
import com.google.protobuf.CodedOutputStream;
import java.io.IOException;

/**
 * Writes nested Java messages using length-delimited protobuf encoding.
 */
public class MessageFieldWriter<MessageType> implements IFieldWriter<MessageType> {
    private final MessageWriter<MessageType> messageWriter;

    MessageFieldWriter(MessageWriter<MessageType> messageWriter) {
        this.messageWriter = messageWriter;
    }

    @Override
    public MessageType getDefaultValue() {
        return null;
    }

    @Override
    public void write(MessageType message, CodedOutputStream output) throws IOException {
        // Here we write the size of the serialized message, without including the size it takes to write the size value
        // itself
        output.writeUInt32NoTag(messageWriter.getSerializedSize(message));
        messageWriter.write(message, output);
    }

    @Override
    public int getSerializedSize(MessageType message) {
        // Here we include both the size of the message and the size of the size value itself
        int dataSize = messageWriter.getSerializedSize(message);
        return CodedOutputStream.computeUInt32SizeNoTag(dataSize)
                + dataSize;
    }
}
