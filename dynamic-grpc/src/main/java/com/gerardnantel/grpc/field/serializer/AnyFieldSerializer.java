package com.gerardnantel.grpc.field.serializer;

import com.google.protobuf.CodedOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Serializes mapped values into protobuf Any fields.
 */
public class AnyFieldSerializer implements IFieldSerializer {
    private static final int anyTagsSize = CodedOutputStream.computeTagSize(1)
            + CodedOutputStream.computeTagSize(2);
    private static final int typeUrlTag = 10;
    private static final int valueTag = 18;

    private final int tag;

    private final int tagSize;

    // TODO: Concurrent HashMap?
    private final Map<String, IFieldSerializer> serializersByTypeUrl = new HashMap<>();

    AnyFieldSerializer(int tag) {
        this.tag = tag;
        tagSize = CodedOutputStream.computeTagSize(tag);
    }

    @Override
    // Byte layout: <field-tag> <any-message-size> <type-url-tag> <type-url-size> <type-url> <value-tag> <value-size>
    // <value>
    public <MessageType> void serialize(MessageType message, CodedOutputStream output) throws IOException {
        for (Map.Entry<String, IFieldSerializer> entry : serializersByTypeUrl.entrySet()) {
            IFieldSerializer serializer = entry.getValue();
            int valueSizeWithLengthHeader = serializer.getSerializedSize(message);
            if (valueSizeWithLengthHeader != 0) {
                String typeUrl = entry.getKey();

                output.writeUInt32NoTag(tag);
                output.writeUInt32NoTag(getAnyMessageSerializedSize(typeUrl, valueSizeWithLengthHeader));

                output.writeUInt32NoTag(typeUrlTag);
                output.writeStringNoTag(typeUrl);

                output.writeUInt32NoTag(valueTag);
                serializer.serialize(message, output);
                return;
            }
        }
    }

    @Override
    public <MessageType> int getSerializedSize(MessageType message) {
        for (Map.Entry<String, IFieldSerializer> entry : serializersByTypeUrl.entrySet()) {
            IFieldSerializer serializer = entry.getValue();
            int valueSizeWithLengthHeader = serializer.getSerializedSize(message);
            if (valueSizeWithLengthHeader != 0) {
                int dataSize = getAnyMessageSerializedSize(entry.getKey(), valueSizeWithLengthHeader);
                return tagSize
                        + CodedOutputStream.computeUInt32SizeNoTag(dataSize)
                        + dataSize;
            }
        }
        return 0;
    }

    private int getAnyMessageSerializedSize(String typeUrl, int valueSizeWithLengthHeader) {
        int typeUrlSize = typeUrl.length();
        // NOTE: value size includes the tag size
        return anyTagsSize
                + CodedOutputStream.computeUInt32SizeNoTag(typeUrlSize)
                + typeUrlSize
                + valueSizeWithLengthHeader;
    }

    public void addFieldSerializer(String typeUrl, IFieldSerializer serializer) {
        if (serializer instanceof AnyFieldSerializer) {
            serializersByTypeUrl.putAll(((AnyFieldSerializer) serializer).serializersByTypeUrl);
        } else {
            serializersByTypeUrl.put(typeUrl, serializer);
        }
    }
}
