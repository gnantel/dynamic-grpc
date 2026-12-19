package com.gerardnantel.grpc.field.reader;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.google.protobuf.CodedInputStream;
import java.io.IOException;

/**
 * Reads protobuf enum numbers into descriptor-mapped Java enum constants.
 */
class EnumFieldReader<EnumType> implements IFieldReader<EnumType> {
    private final FieldMetadata field;

    EnumFieldReader(FieldMetadata field) {
        this.field = field;
    }

    @Override
    @SuppressWarnings("unchecked")
    public EnumType read(CodedInputStream input) throws IOException {
        return (EnumType) field.getJavaEnumValue(input.readEnum());
    }
}
