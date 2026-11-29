package com.gerardnantel.grpc.field.reader;

import com.gerardnantel.grpc.utils.IIntegerKeyedCollection;
import com.gerardnantel.grpc.utils.IntegerKeyedCollectionFactory;
import com.google.protobuf.CodedInputStream;
import java.io.IOException;
import java.util.Arrays;

/**
 * Reads protobuf enum numbers into Java enum constants by ordinal.
 */
class EnumFieldReader<EnumType extends Enum<EnumType>> implements IFieldReader<EnumType> {
    private final IIntegerKeyedCollection<EnumType> enumValuesByOrdinal;

    EnumFieldReader(Class<EnumType> enumType) {
        enumValuesByOrdinal = getEnumValuesByOrdinal(enumType);
    }

    @SuppressWarnings("EnumOrdinal")
    private IIntegerKeyedCollection<EnumType> getEnumValuesByOrdinal(Class<EnumType> enumType) {
        EnumType[] enumConstants = enumType.getEnumConstants();

        IIntegerKeyedCollection<EnumType> enumValuesByOrdinal = IntegerKeyedCollectionFactory.create(
                Arrays.asList(enumConstants),
                Enum::ordinal
        );

        for (EnumType enumConstant : enumConstants) {
            enumValuesByOrdinal.add(enumConstant.ordinal(), enumConstant);
        }

        return enumValuesByOrdinal;
    }

    @Override
    public EnumType read(CodedInputStream input) throws IOException {
        int value = input.readEnum();
        return enumValuesByOrdinal.get(value);
    }
}
