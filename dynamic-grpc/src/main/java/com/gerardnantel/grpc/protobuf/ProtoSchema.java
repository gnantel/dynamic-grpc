package com.gerardnantel.grpc.protobuf;

import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorSet;
import com.google.protobuf.Descriptors;
import com.google.protobuf.Descriptors.Descriptor;
import com.google.protobuf.Descriptors.FileDescriptor;
import com.google.protobuf.Descriptors.ServiceDescriptor;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Indexes protobuf message and service descriptors for schema-aware dynamic mapping.
 *
 * <p>
 * Schemas can be created from generated file descriptors or loaded from a compiled descriptor set. Descriptor-set dependencies are resolved
 * by file name independently of their order in the set.
 */
public final class ProtoSchema {
    private final Map<String, Descriptor> messagesByName = new HashMap<>();
    private final Map<String, ServiceDescriptor> servicesByName = new HashMap<>();

    private ProtoSchema(Iterable<FileDescriptor> files) {
        for (FileDescriptor file : files) {
            indexFile(file);
        }
    }

    private void indexFile(FileDescriptor file) {
        file.getMessageTypes().forEach(this::indexMessage);
        file.getServices().forEach(this::indexService);
    }

    private void indexMessage(Descriptor message) {
        Descriptor existing = messagesByName.putIfAbsent(message.getFullName(), message);
        if (existing != null && existing != message) {
            throw new IllegalArgumentException("Schema contains conflicting protobuf messages named " + message.getFullName());
        }
        message.getNestedTypes().forEach(this::indexMessage);
    }

    private void indexService(ServiceDescriptor service) {
        ServiceDescriptor existing = servicesByName.putIfAbsent(service.getFullName(), service);
        if (existing != null && existing != service) {
            throw new IllegalArgumentException("Schema contains conflicting protobuf services named " + service.getFullName());
        }
    }

    /**
     * Creates a schema from generated protobuf file descriptors.
     *
     * @param files
     *            generated file descriptors to index, including any roots whose dependencies should be traversed
     * @return indexed schema
     * @throws NullPointerException
     *             when {@code files} or one of its elements is {@code null}
     */
    public static ProtoSchema from(FileDescriptor... files) {
        Set<FileDescriptor> descriptors = new HashSet<>();
        for (FileDescriptor file : files) {
            collectFileAndDependencies(file, descriptors);
        }
        return new ProtoSchema(descriptors);
    }

    private static void collectFileAndDependencies(FileDescriptor file, Set<FileDescriptor> descriptors) {
        if (descriptors.add(file)) {
            file.getDependencies().forEach(dependency -> collectFileAndDependencies(dependency, descriptors));
        }
    }

    /**
     * Loads a compiled protobuf descriptor set.
     *
     * <p>
     * The descriptor set must contain every imported file needed by its roots, such as output produced by {@code protoc
     * --include_imports --descriptor_set_out=...}.
     *
     * @param path
     *            descriptor-set file
     * @return indexed schema
     * @throws IOException
     *             when the file cannot be read or parsed
     * @throws Descriptors.DescriptorValidationException
     *             when protobuf descriptor validation fails
     * @throws IllegalArgumentException
     *             when an imported descriptor is missing or imports form a cycle
     */
    public static ProtoSchema load(Path path) throws IOException, Descriptors.DescriptorValidationException {
        try (InputStream input = Files.newInputStream(path)) {
            return load(input);
        }
    }

    /**
     * Loads a compiled protobuf descriptor set from a classpath resource.
     *
     * <p>
     * Resource names follow {@link Class#getResourceAsStream(String)} semantics. Use a leading slash for an absolute classpath name or omit
     * it for a name relative to the anchor class's package.
     *
     * @param anchor
     *            class whose loader and package resolve the resource name
     * @param resourceName
     *            absolute or package-relative descriptor-set resource name
     * @return indexed schema
     * @throws IOException
     *             when the descriptor set cannot be read or parsed
     * @throws Descriptors.DescriptorValidationException
     *             when protobuf descriptor validation fails
     * @throws IllegalArgumentException
     *             when the resource does not exist or its descriptors are incomplete or conflicting
     * @throws NullPointerException
     *             when {@code anchor} or {@code resourceName} is {@code null}
     */
    public static ProtoSchema loadResource(Class<?> anchor, String resourceName)
            throws IOException, Descriptors.DescriptorValidationException {
        try (InputStream input = anchor.getResourceAsStream(resourceName)) {
            if (input == null) {
                throw new IllegalArgumentException("Classpath contains no protobuf descriptor set at " + resourceName);
            }
            return load(input);
        }
    }

    /**
     * Loads a compiled protobuf descriptor set from a stream.
     *
     * <p>
     * The caller retains ownership of the stream. The descriptor set must contain every imported file needed by its roots.
     *
     * @param input
     *            descriptor-set stream
     * @return indexed schema
     * @throws IOException
     *             when the descriptor set cannot be read or parsed
     * @throws Descriptors.DescriptorValidationException
     *             when protobuf descriptor validation fails
     * @throws IllegalArgumentException
     *             when an imported descriptor is missing, imports form a cycle, or definitions conflict
     */
    public static ProtoSchema load(InputStream input) throws IOException, Descriptors.DescriptorValidationException {
        FileDescriptorSet descriptorSet = FileDescriptorSet.parseFrom(input);
        return new ProtoSchema(buildFileDescriptors(descriptorSet));
    }

    private static Iterable<FileDescriptor> buildFileDescriptors(FileDescriptorSet descriptorSet)
            throws Descriptors.DescriptorValidationException {
        Map<String, FileDescriptorProto> protosByName = indexDescriptorProtosByName(descriptorSet);
        Map<String, FileDescriptor> filesByName = new HashMap<>();
        for (String fileName : protosByName.keySet()) {
            buildFileDescriptor(fileName, protosByName, filesByName, new HashSet<>());
        }
        return filesByName.values();
    }

    private static Map<String, FileDescriptorProto> indexDescriptorProtosByName(FileDescriptorSet descriptorSet) {
        Map<String, FileDescriptorProto> protosByName = new HashMap<>();
        for (FileDescriptorProto proto : descriptorSet.getFileList()) {
            FileDescriptorProto existing = protosByName.putIfAbsent(proto.getName(), proto);
            if (existing != null && !existing.equals(proto)) {
                throw new IllegalArgumentException("Descriptor set contains conflicting definitions for " + proto.getName());
            }
        }
        return protosByName;
    }

    private static FileDescriptor buildFileDescriptor(
            String fileName,
            Map<String, FileDescriptorProto> protosByName,
            Map<String, FileDescriptor> filesByName,
            Set<String> filesBeingBuilt
    ) throws Descriptors.DescriptorValidationException {
        FileDescriptor existing = filesByName.get(fileName);
        if (existing != null) {
            return existing;
        }
        if (!filesBeingBuilt.add(fileName)) {
            throw new IllegalArgumentException("Descriptor imports contain a cycle at " + fileName);
        }

        FileDescriptorProto proto = protosByName.get(fileName);
        if (proto == null) {
            throw new IllegalArgumentException("Descriptor set is missing imported file " + fileName);
        }
        FileDescriptor[] dependencies = new FileDescriptor[proto.getDependencyCount()];
        for (int index = 0; index < dependencies.length; index++) {
            dependencies[index] = buildFileDescriptor(
                    proto.getDependency(index),
                    protosByName,
                    filesByName,
                    filesBeingBuilt
            );
        }
        FileDescriptor file = FileDescriptor.buildFrom(proto, dependencies);
        filesByName.put(fileName, file);
        filesBeingBuilt.remove(fileName);
        return file;
    }

    /**
     * Returns a message descriptor by its full protobuf name.
     *
     * @param fullName
     *            fully qualified protobuf message name
     * @return message descriptor
     * @throws IllegalArgumentException
     *             when the schema contains no message with that name
     */
    public Descriptor getMessageDescriptor(String fullName) {
        Descriptor descriptor = messagesByName.get(fullName);
        if (descriptor == null) {
            throw new IllegalArgumentException("Schema contains no protobuf message named " + fullName);
        }
        return descriptor;
    }

    /**
     * Returns a service descriptor by its full protobuf name.
     *
     * @param fullName
     *            fully qualified protobuf service name
     * @return service descriptor
     * @throws IllegalArgumentException
     *             when the schema contains no service with that name
     */
    public ServiceDescriptor getServiceDescriptor(String fullName) {
        ServiceDescriptor descriptor = servicesByName.get(fullName);
        if (descriptor == null) {
            throw new IllegalArgumentException("Schema contains no protobuf service named " + fullName);
        }
        return descriptor;
    }

}
