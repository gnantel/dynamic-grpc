package com.gerardnantel.grpc.field.reader;

import java.io.IOException;
import java.util.Arrays;

import com.google.protobuf.CodedInputStream;

import com.gerardnantel.grpc.utils.IIntegerKeyedCollection;
import com.gerardnantel.grpc.utils.IntegerKeyedCollectionFactory;

class EnumFieldReader<EnumType extends Enum<EnumType>> implements IFieldReader<EnumType> {
    private final IIntegerKeyedCollection<EnumType> enumValuesByOrdinal;

    EnumFieldReader(Class<EnumType> enumType) {
        enumValuesByOrdinal = getEnumValuesByOrdinal(enumType);
    }

    private IIntegerKeyedCollection<EnumType> getEnumValuesByOrdinal(Class<EnumType> enumType) {
        EnumType[] enumConstants = enumType.getEnumConstants();
//        int maxOrdinal = 0;
//        for (EnumType enumConstant : enumConstants) {
//            if (enumConstant.ordinal() > maxOrdinal) {
//                maxOrdinal = enumConstant.ordinal();
//            }
//        }

        IIntegerKeyedCollection<EnumType> enumValuesByOrdinal =
                IntegerKeyedCollectionFactory.create(Arrays.asList(enumConstants), Enum::ordinal);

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