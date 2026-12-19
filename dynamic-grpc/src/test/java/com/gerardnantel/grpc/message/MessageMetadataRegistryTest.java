package com.gerardnantel.grpc.message;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.ProtoBufType;
import com.google.protobuf.DescriptorProtos.EnumDescriptorProto;
import com.google.protobuf.DescriptorProtos.EnumValueDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.Descriptors.EnumDescriptor;
import com.google.protobuf.Descriptors.FileDescriptor;
import java.lang.reflect.Field;
import org.junit.Test;

/**
 * Verifies discovery registry copies isolate validation-time metadata changes.
 */
public class MessageMetadataRegistryTest {
    @Test
    public void copiedRegistryDoesNotAttachEnumMappingsToSharedMetadata() throws Exception {
        FieldMetadata sharedField = fieldMetadata();
        MessageMetadata sharedMessage = new MessageMetadata(
                RegistryCopyMessage.class,
                RegistryCopyMessage.class,
                "type.googleapis.com/example.RegistryCopyMessage"
        );
        sharedMessage.addField(sharedField);
        MessageMetadataRegistry sharedRegistry = new MessageMetadataRegistry();
        sharedRegistry.register(sharedMessage);

        MessageMetadataRegistry discoveryRegistry = sharedRegistry.copy();
        FieldMetadata discoveredField = discoveryRegistry.getForType(RegistryCopyMessage.class).getFields().get(0);
        discoveredField.validateAndAttachEnumMapping(enumDescriptor());

        assertEquals(0, discoveredField.getEnumNumber(RegistryCopyStatus.FIRST));
        assertEnumMappingMissing(sharedField);
    }

    private static FieldMetadata fieldMetadata() throws Exception {
        Field field = RegistryCopyMessage.class.getDeclaredField("status");
        return new FieldMetadata(
                field,
                RegistryCopyStatus.class,
                RegistryCopyStatus.class,
                ProtoBufType.Enum,
                1,
                null,
                null
        );
    }

    private static EnumDescriptor enumDescriptor() throws Exception {
        FileDescriptorProto file = FileDescriptorProto.newBuilder()
                .setName("registry-copy.proto")
                .setPackage("example")
                .addEnumType(
                        EnumDescriptorProto.newBuilder()
                                .setName("Status")
                                .addValue(enumValue("FIRST", 0))
                )
                .build();
        return FileDescriptor.buildFrom(file, new FileDescriptor[0]).findEnumTypeByName("Status");
    }

    private static EnumValueDescriptorProto enumValue(String name, int number) {
        return EnumValueDescriptorProto.newBuilder().setName(name).setNumber(number).build();
    }

    private static void assertEnumMappingMissing(FieldMetadata field) {
        try {
            field.getEnumNumber(RegistryCopyStatus.FIRST);
            fail("Expected the shared field to remain without an enum mapping");
        } catch (IllegalStateException exception) {
            assertEquals(
                    "Java enum field " + RegistryCopyMessage.class.getName()
                            + ".status requires a ProtoSchema with its protobuf enum descriptor",
                    exception.getMessage()
            );
        }
    }

    private static final class RegistryCopyMessage {
        @SuppressWarnings("UnusedVariable")
        private RegistryCopyStatus status;
    }

    private enum RegistryCopyStatus {
        FIRST
    }
}
