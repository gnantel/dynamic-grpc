package com.gerardnantel.grpc.field.writer;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.google.protobuf.CodedOutputStream;
import java.io.IOException;

/**
 * Writes descriptor-mapped Java enum constants as protobuf enum numbers.
 */
class EnumFieldWriter<E extends Enum<E>> implements IFieldWriter<E> {
    private final FieldMetadata field;

    EnumFieldWriter(FieldMetadata field) {
        this.field = field;
    }

    @Override
    public void write(E value, CodedOutputStream output) throws IOException {
        output.writeEnumNoTag(field.getEnumNumber(value));
    }

    @Override
    public int getSerializedSize(E value) {
        return CodedOutputStream.computeEnumSizeNoTag(field.getEnumNumber(value));
    }
}
