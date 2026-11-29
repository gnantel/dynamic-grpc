package com.gerardnantel.grpc.field;

import static com.google.protobuf.WireFormat.WIRETYPE_FIXED32;
import static com.google.protobuf.WireFormat.WIRETYPE_FIXED64;
import static com.google.protobuf.WireFormat.WIRETYPE_LENGTH_DELIMITED;
import static com.google.protobuf.WireFormat.WIRETYPE_START_GROUP;
import static com.google.protobuf.WireFormat.WIRETYPE_VARINT;

/**
 * Enumerates supported protobuf field types and their wire encodings.
 */
public enum ProtoBufType {
    InferredAutomatically(-1),
    Double(WIRETYPE_FIXED64),
    Float(WIRETYPE_FIXED32),
    Int64(WIRETYPE_VARINT),
    UInt64(WIRETYPE_VARINT),
    Int32(WIRETYPE_VARINT),
    Fixed64(WIRETYPE_FIXED64),
    Fixed32(WIRETYPE_FIXED32),
    Bool(WIRETYPE_VARINT, true),
    String(WIRETYPE_LENGTH_DELIMITED),
    Group(WIRETYPE_START_GROUP),
    Message(WIRETYPE_LENGTH_DELIMITED),
    Bytes(WIRETYPE_LENGTH_DELIMITED),
    UInt32(WIRETYPE_VARINT),
    Enum(WIRETYPE_VARINT),
    SFixed32(WIRETYPE_FIXED32),
    SFixed64(WIRETYPE_FIXED64),
    SInt32(WIRETYPE_VARINT),
    SInt64(WIRETYPE_VARINT);

    private final int wireType;
    private final boolean fixedSize;
    private final boolean packable;

    ProtoBufType(int wireType) {
        this(
                wireType,
                wireType == WIRETYPE_FIXED32
                        || wireType == WIRETYPE_FIXED64
        );
    }

    ProtoBufType(int wireType, boolean fixedSize) {
        this.wireType = wireType;
        this.fixedSize = fixedSize;
        packable = wireType == WIRETYPE_VARINT
                || wireType == WIRETYPE_FIXED32
                || wireType == WIRETYPE_FIXED64;
    }

    public int getWireType() {
        if (wireType == -1) {
            throw new IllegalStateException("Should not query wire type for default ProtoBufType");
        }
        return wireType;
    }

    public boolean isFixedSize() {
        return fixedSize;
    }

    public boolean isPackable() {
        return packable;
    }
}
