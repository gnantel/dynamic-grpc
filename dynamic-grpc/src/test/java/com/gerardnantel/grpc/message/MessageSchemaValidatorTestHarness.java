package com.gerardnantel.grpc.message;

import static com.gerardnantel.grpc.message.MessageSchemaValidatorFixture.AllShapesMessage;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.gerardnantel.grpc.field.FieldMetadataFactory;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.gerardnantel.grpc.service.MethodMetadata;
import com.gerardnantel.grpc.service.ServiceMetadata;
import com.google.protobuf.AnyProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.Descriptors.Descriptor;
import com.google.protobuf.Descriptors.FileDescriptor;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Optional;

/**
 * Builds validators and verifies aggregated schema mismatch diagnostics.
 */
final class MessageSchemaValidatorTestHarness {
    private MessageSchemaValidatorTestHarness() {
    }

    static void assertMismatch(FileDescriptorProto file, String... expectedFragments) throws Exception {
        ValidationFixture fixture = fixture(file);
        assertMismatch(fixture.validator, fixture.javaMessageMetadata, fixture.protobufMessageDescriptor, expectedFragments);
    }

    static void assertMismatch(
            FileDescriptorProto file,
            Class<?> javaMessageType,
            String protobufMessageName,
            String... expectedFragments
    ) throws Exception {
        ValidationFixture fixture = fixture(file, javaMessageType, protobufMessageName);
        assertMismatch(fixture.validator, fixture.javaMessageMetadata, fixture.protobufMessageDescriptor, expectedFragments);
    }

    static void assertMismatch(
            MessageSchemaValidator validator,
            MessageMetadata javaMessage,
            Descriptor protobufMessage,
            String... expectedFragments
    ) {
        try {
            validator.validate(javaMessage, protobufMessage);
            fail("Expected message schema validation to fail");
        } catch (IllegalArgumentException exception) {
            for (String expectedFragment : expectedFragments) {
                assertTrue(exception.getMessage(), exception.getMessage().contains(expectedFragment));
            }
        }
    }

    static ValidationFixture fixture(FileDescriptorProto file) throws Exception {
        return fixture(file, AllShapesMessage.class, "example.AllShapesMessage");
    }

    static ValidationFixture fixture(
            FileDescriptorProto file,
            Class<?> javaMessageType,
            String protobufMessageName
    ) throws Exception {
        return fixture(file, (Type) javaMessageType, protobufMessageName);
    }

    static ValidationFixture fixture(
            FileDescriptorProto file,
            Type javaMessageType,
            String protobufMessageName
    ) throws Exception {
        FileDescriptor descriptorFile = FileDescriptor.buildFrom(file, new FileDescriptor[] {AnyProto.getDescriptor()});
        ProtoSchema schema = ProtoSchema.from(descriptorFile);
        return fixture(schema.getMessageDescriptor(protobufMessageName), schema, javaMessageType);
    }

    static ValidationFixture fixture(
            FileDescriptorProto rootFile,
            FileDescriptorProto schemaFile,
            Class<?> javaMessageType,
            String protobufMessageName
    ) throws Exception {
        FileDescriptor rootDescriptorFile = FileDescriptor.buildFrom(rootFile, new FileDescriptor[] {AnyProto.getDescriptor()});
        FileDescriptor schemaDescriptorFile = FileDescriptor.buildFrom(schemaFile, new FileDescriptor[] {AnyProto.getDescriptor()});
        return fixture(
                rootDescriptorFile.findMessageTypeByName(simpleName(protobufMessageName)),
                ProtoSchema.from(schemaDescriptorFile),
                javaMessageType
        );
    }

    private static ValidationFixture fixture(
            Descriptor protobufMessageDescriptor,
            ProtoSchema schema,
            Type javaMessageType
    ) {
        MessageMetadataRegistry registry = discoverMetadata(javaMessageType);
        return new ValidationFixture(
                new MessageSchemaValidator(registry, schema),
                registry.getForType(javaMessageType),
                protobufMessageDescriptor,
                schema
        );
    }

    private static String simpleName(String protobufMessageName) {
        int packageSeparator = protobufMessageName.lastIndexOf('.');
        return packageSeparator < 0 ? protobufMessageName : protobufMessageName.substring(packageSeparator + 1);
    }

    private static MessageMetadataRegistry discoverMetadata(Type javaMessageType) {
        MethodMetadata method = mock(MethodMetadata.class);
        when(method.getRequestType()).thenReturn(javaMessageType);
        when(method.getResponseType()).thenReturn(javaMessageType);
        ServiceMetadata service = mock(ServiceMetadata.class);
        when(service.getMethods()).thenReturn(List.of(method));

        MessageMetadataRegistry registry = new MessageMetadataRegistry();
        MessageFieldDiscovery fieldDiscovery = new MessageFieldDiscovery(new FieldMetadataFactory(), Optional.empty());
        new MessageMetadataDiscoverer(registry, fieldDiscovery, service).discoverMessages();
        return registry;
    }

    /** Holds one validator invocation's discovered metadata and protobuf schema. */
    record ValidationFixture(
            MessageSchemaValidator validator,
            MessageMetadata javaMessageMetadata,
            Descriptor protobufMessageDescriptor,
            ProtoSchema schema
    ) {
    }
}
