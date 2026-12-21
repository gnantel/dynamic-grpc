package com.gerardnantel.grpc.field;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;

import com.gerardnantel.grpc.ProtoEnumName;
import com.google.protobuf.DescriptorProtos.EnumDescriptorProto;
import com.google.protobuf.DescriptorProtos.EnumOptions;
import com.google.protobuf.DescriptorProtos.EnumValueDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.Descriptors.EnumDescriptor;
import com.google.protobuf.Descriptors.FileDescriptor;
import com.google.protobuf.InvalidProtocolBufferException;
import org.junit.Test;

/**
 * Verifies descriptor-backed Java enum name and number mappings.
 */
public class EnumMappingTest {
    @Test
    public void mapsNamesToNonContiguousNumbersIndependentlyOfJavaOrder() throws Exception {
        EnumMapping mapping = mapping();

        assertEquals(11, mapping.numberFor(Status.SECOND));
        assertEquals(1, mapping.numberFor(Status.FIRST));
        assertEquals(7, mapping.numberFor(Status.THIRD));
    }

    @Test
    public void appliesOptionalNameOverrides() throws Exception {
        assertEquals(7, mapping().numberFor(Status.THIRD_ALIAS));
    }

    @Test
    public void parsesAliasesToFirstDeclaredJavaConstantForNumber() throws Exception {
        assertSame(Status.THIRD_ALIAS, mapping().javaValueFor(7));
    }

    @Test
    public void rejectsUnmappedDescriptorNumbersWithProtobufParsingException() throws Exception {
        try {
            mapping().javaValueFor(0);
            fail("Expected an unmapped enum number to fail parsing");
        } catch (InvalidProtocolBufferException exception) {
            assertEquals(
                    "Unknown numeric value 0 for protobuf enum example.Status",
                    exception.getMessage()
            );
        }
    }

    @Test
    public void leavesUnmappedDescriptorDefaultWithoutJavaDefault() throws Exception {
        assertNull(mapping().defaultJavaValue());
    }

    private static EnumMapping mapping() throws Exception {
        return EnumMapping.create(Status.class, enumDescriptor());
    }

    private static EnumDescriptor enumDescriptor() throws Exception {
        FileDescriptorProto file = FileDescriptorProto.newBuilder()
                .setName("enum-mapping.proto")
                .setPackage("example")
                .addEnumType(
                        EnumDescriptorProto.newBuilder()
                                .setName("Status")
                                .setOptions(EnumOptions.newBuilder().setAllowAlias(true))
                                .addValue(enumValue("UNMAPPED_DEFAULT", 0))
                                .addValue(enumValue("FIRST", 1))
                                .addValue(enumValue("SECOND", 11))
                                .addValue(enumValue("THIRD", 7))
                                .addValue(enumValue("THIRD_PROTO", 7))
                )
                .build();
        return FileDescriptor.buildFrom(file, new FileDescriptor[0]).findEnumTypeByName("Status");
    }

    private static EnumValueDescriptorProto enumValue(String name, int number) {
        return EnumValueDescriptorProto.newBuilder().setName(name).setNumber(number).build();
    }

    private enum Status {
        SECOND,
        FIRST,
        @ProtoEnumName("THIRD_PROTO")
        THIRD_ALIAS,
        THIRD
    }
}
