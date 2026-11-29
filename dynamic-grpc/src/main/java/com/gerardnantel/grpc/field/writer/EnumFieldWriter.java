package com.gerardnantel.grpc.field.writer;

import com.google.protobuf.CodedOutputStream;
import java.io.IOException;

/**
 * Writes Java enum ordinals as protobuf enum numbers.
 */
@SuppressWarnings("EnumOrdinal")
public class EnumFieldWriter<E extends Enum<E>> implements IFieldWriter<E> {
    private final E defaultValue;

    EnumFieldWriter(Class<E> enumType) {
        defaultValue = enumType.getEnumConstants()[0];
    }

    @Override
    public E getDefaultValue() {
        return defaultValue;
    }

    @Override
    public void write(E value, CodedOutputStream output) throws IOException {
        output.writeEnumNoTag(value.ordinal());
    }

    @Override
    public int getSerializedSize(E value) {
        return CodedOutputStream.computeEnumSizeNoTag(value.ordinal());
    }
}
