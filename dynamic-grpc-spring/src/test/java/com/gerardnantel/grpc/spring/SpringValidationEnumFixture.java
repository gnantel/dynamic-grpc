package com.gerardnantel.grpc.spring;

import com.google.protobuf.DescriptorProtos.EnumDescriptorProto;
import com.google.protobuf.DescriptorProtos.EnumValueDescriptorProto;

/**
 * Provides the enum descriptor and Java constants used by Spring schema validation tests.
 */
final class SpringValidationEnumFixture {
    private SpringValidationEnumFixture() {
    }

    static EnumDescriptorProto statusDescriptor() {
        return EnumDescriptorProto.newBuilder()
                .setName("ValidationStatus")
                .addValue(enumValue("FIRST", 0))
                .addValue(enumValue("SECOND", 11))
                .build();
    }

    private static EnumValueDescriptorProto enumValue(String name, int number) {
        return EnumValueDescriptorProto.newBuilder().setName(name).setNumber(number).build();
    }

    // Java declaration order intentionally differs from protobuf descriptor order.
    enum ValidationStatus {
        SECOND,
        FIRST
    }
}
