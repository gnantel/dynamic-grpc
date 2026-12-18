package com.gerardnantel.grpc.field.writer;

import com.google.protobuf.CodedOutputStream;
import java.io.IOException;

/**
 * Writes Java enum ordinals as protobuf enum numbers.
 */
@SuppressWarnings("EnumOrdinal")
class EnumFieldWriter<E extends Enum<E>> implements IFieldWriter<E> {
    @Override
    public void write(E value, CodedOutputStream output) throws IOException {
        output.writeEnumNoTag(value.ordinal());
    }

    @Override
    public int getSerializedSize(E value) {
        return CodedOutputStream.computeEnumSizeNoTag(value.ordinal());
    }
}
