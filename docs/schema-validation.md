# Schema validation

A `ProtoSchema` lets the mapper check Java contracts against protobuf
descriptors at binding time. It also enables [field number inference](field-mappings.md#field-numbers)
and supplies the wire numbers for [enums](field-mappings.md#enums).

## Plain Java

Load a compiled descriptor set from the classpath and pass the schema to
`ProtoMapper`. This example uses the [greeting service](../README.md#annotated-services).
For a protobuf message named `example.Greeting`, use
`@ProtoMessage(url = "example.Greeting")` if the Java class has a different
fully qualified name.

```java
import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import io.grpc.BindableService;

ProtoSchema schema = ProtoSchema.loadResource(
        GreetingService.class,
        "/META-INF/protobuf/application.binpb");
ProtoMapper mapper = new ProtoMapper(schema);
BindableService bindableService = mapper.createBindableService(
        new GreetingService());
```

Use the same mapper for `mapper.createClient(GreetingClient.class, channel)`.
Client validation does not contact the server. A leading slash in the resource
name resolves it from the classpath root; without one, the name is relative
to the anchor class's package.

Other schema sources:

- `ProtoSchema.from(fileDescriptor)` indexes a generated protobuf file
  descriptor and its imports. You can pass several root descriptors.
- `ProtoSchema.load(path)` reads a compiled descriptor set from a `Path`.
- `ProtoSchema.load(inputStream)` reads a descriptor set without closing
  the stream. The caller is responsible for closing it.

`new ProtoMapper()` can bind services whose messages declare enum fields, but
parsing or serializing an enum value requires `new ProtoMapper(schema)`.
Schema-free mapping never falls back to Java ordinals.

## Build a descriptor set with Maven

The ascopes protobuf Maven plugin can produce a descriptor set without
generating Java sources:

```xml
<plugin>
    <groupId>io.github.ascopes</groupId>
    <artifactId>protobuf-maven-plugin</artifactId>
    <version>${protobuf-maven-plugin.version}</version>
    <configuration>
        <javaEnabled>false</javaEnabled>
        <protoc kind="binary-maven">
            <version>${protobuf.version}</version>
        </protoc>
        <outputDescriptorFile>${project.build.outputDirectory}/META-INF/protobuf/application.binpb</outputDescriptorFile>
        <outputDescriptorIncludeImports>true</outputDescriptorIncludeImports>
    </configuration>
    <executions>
        <execution>
            <goals>
                <goal>generate</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

`${project.build.outputDirectory}` is Maven's packaged classes directory, so
the descriptor is included in the application JAR at
`META-INF/protobuf/application.binpb`. Including imports is required because
`ProtoSchema` resolves every imported descriptor in the set.

## Spring Boot

Declare a `ProtoSchema` bean to validate discovered services before Spring
gRPC exposes them. The default client mapper also uses this bean when
resolving [imported clients](spring-clients.md#schema-and-overrides).

```java
@Configuration
class ProtobufSchemaConfiguration {
    @Bean
    ProtoSchema protoSchema() throws IOException,
            Descriptors.DescriptorValidationException {
        return ProtoSchema.loadResource(
                ProtobufSchemaConfiguration.class,
                "/META-INF/protobuf/application.binpb");
    }
}
```

Without a `ProtoSchema` bean, Spring retains schema-free discovery. Services can
start with enum fields, but parsing or serializing an enum value fails because
schema-free mapping never falls back to Java ordinals.

## What validation checks

The service name must match the full protobuf service name. A missing
service descriptor stops validation because no RPC descriptors are available.

- **Servers** must implement every RPC in the descriptor.
- **Clients** may declare a subset. For example, a client that calls only
  `Greet` need not declare `Watch` even if both belong to the same service.
- **Both** reject duplicate Java RPC mappings and check each declared RPC's
  name, streaming directions and complete request and response message graphs.
  An unmapped descriptor field is an error even if the Java message can
  [retain unknown fields](field-mappings.md#unknown-fields).

One failure reports the mismatches that can be evaluated for the resolved service.
Validation checks that Java enum names or `@ProtoEnumName` overrides resolve to
descriptor values. Protobuf values without Java constants remain valid schema
values and fail with `InvalidProtocolBufferException` only when parsed.
