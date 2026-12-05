package com.gerardnantel.grpc.protobuf;

import static org.junit.Assert.assertEquals;

import com.google.protobuf.DescriptorProtos.DescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorSet;
import com.google.protobuf.DescriptorProtos.MethodDescriptorProto;
import com.google.protobuf.DescriptorProtos.ServiceDescriptorProto;
import com.google.protobuf.Descriptors.FileDescriptor;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * Verifies descriptor indexing, dependency resolution, and rejection of missing schema entries.
 */
public class ProtoSchemaTest {
    private static final String MESSAGE_NAME = "example.Request";
    private static final String NESTED_MESSAGE_NAME = "example.Request.Nested";
    private static final String SERVICE_NAME = "example.Echo";

    @Rule
    public final TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void indexesGeneratedDescriptorsAndDependencies() throws Exception {
        FileDescriptor messageFile = FileDescriptor.buildFrom(createMessageFile(), new FileDescriptor[0]);
        FileDescriptor serviceFile = FileDescriptor.buildFrom(createServiceFile(), new FileDescriptor[] {messageFile});

        ProtoSchema schema = ProtoSchema.from(serviceFile);

        assertEquals(MESSAGE_NAME, schema.getMessageDescriptor(MESSAGE_NAME).getFullName());
        assertEquals(NESTED_MESSAGE_NAME, schema.getMessageDescriptor(NESTED_MESSAGE_NAME).getFullName());
        assertEquals(SERVICE_NAME, schema.getServiceDescriptor(SERVICE_NAME).getFullName());
    }

    private static FileDescriptorProto createMessageFile() {
        DescriptorProto request = DescriptorProto.newBuilder()
                .setName("Request")
                .addNestedType(DescriptorProto.newBuilder().setName("Nested"))
                .build();
        return FileDescriptorProto.newBuilder()
                .setName("messages.proto")
                .setPackage("example")
                .addMessageType(request)
                .build();
    }

    private static FileDescriptorProto createServiceFile() {
        MethodDescriptorProto method = MethodDescriptorProto.newBuilder()
                .setName("Call")
                .setInputType("." + MESSAGE_NAME)
                .setOutputType("." + MESSAGE_NAME)
                .build();
        ServiceDescriptorProto service = ServiceDescriptorProto.newBuilder()
                .setName("Echo")
                .addMethod(method)
                .build();
        return FileDescriptorProto.newBuilder()
                .setName("service.proto")
                .setPackage("example")
                .addDependency("messages.proto")
                .addService(service)
                .build();
    }

    @Test
    public void indexesGeneratedRootsWithSharedFileNames() throws Exception {
        FileDescriptor first = FileDescriptor.buildFrom(createMessageFile(), new FileDescriptor[0]);
        FileDescriptor second = FileDescriptor.buildFrom(
                createMessageFile().toBuilder().setPackage("other").build(),
                new FileDescriptor[0]
        );

        ProtoSchema schema = ProtoSchema.from(first, second);

        assertEquals(MESSAGE_NAME, schema.getMessageDescriptor(MESSAGE_NAME).getFullName());
        assertEquals("other.Request", schema.getMessageDescriptor("other.Request").getFullName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsConflictingGeneratedMessageNames() throws Exception {
        FileDescriptor first = FileDescriptor.buildFrom(createMessageFile(), new FileDescriptor[0]);
        FileDescriptor second = FileDescriptor.buildFrom(
                createMessageFile().toBuilder().setName("other.proto").build(),
                new FileDescriptor[0]
        );

        ProtoSchema.from(first, second);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsConflictingGeneratedServiceNames() throws Exception {
        FileDescriptor messages = FileDescriptor.buildFrom(createMessageFile(), new FileDescriptor[0]);
        FileDescriptor first = FileDescriptor.buildFrom(createServiceFile(), new FileDescriptor[] {messages});
        FileDescriptor second = FileDescriptor.buildFrom(
                createServiceFile().toBuilder().setName("other-service.proto").build(),
                new FileDescriptor[] {messages}
        );

        ProtoSchema.from(first, second);
    }

    @Test
    public void loadsDescriptorSetsIndependentOfFileOrder() throws Exception {
        Path descriptorSet = writeDescriptorSet(
                FileDescriptorSet.newBuilder()
                        .addFile(createServiceFile())
                        .addFile(createMessageFile())
                        .build()
        );

        ProtoSchema schema = ProtoSchema.load(descriptorSet);

        assertEquals(SERVICE_NAME, schema.getServiceDescriptor(SERVICE_NAME).getFullName());
    }

    @Test
    public void loadsDescriptorSetsFromStreams() throws Exception {
        FileDescriptorSet descriptorSet = FileDescriptorSet.newBuilder()
                .addFile(createMessageFile())
                .build();

        ProtoSchema schema = ProtoSchema.load(new ByteArrayInputStream(descriptorSet.toByteArray()));

        assertEquals(MESSAGE_NAME, schema.getMessageDescriptor(MESSAGE_NAME).getFullName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsMissingClasspathResources() throws Exception {
        ProtoSchema.loadResource(ProtoSchemaTest.class, "missing.binpb");
    }

    private Path writeDescriptorSet(FileDescriptorSet descriptorSet) throws Exception {
        Path path = temporaryFolder.newFile("schema.bin").toPath();
        Files.write(path, descriptorSet.toByteArray());
        return path;
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsMissingImportedDescriptors() throws Exception {
        ProtoSchema.load(writeDescriptorSet(FileDescriptorSet.newBuilder().addFile(createServiceFile()).build()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsConflictingDescriptorSetFileNames() throws Exception {
        FileDescriptorProto conflicting = createMessageFile().toBuilder().setPackage("other").build();
        FileDescriptorSet descriptorSet = FileDescriptorSet.newBuilder()
                .addFile(createMessageFile())
                .addFile(conflicting)
                .build();

        ProtoSchema.load(writeDescriptorSet(descriptorSet));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsMissingMessageNames() throws Exception {
        ProtoSchema.from().getMessageDescriptor("example.Missing");
    }

}
