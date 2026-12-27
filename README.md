# dynamic-grpc

`dynamic-grpc` maps annotated Java types directly to protobuf messages,
gRPC services and clients at runtime. It is an experimental proof of concept
being modernized into a maintained library; it is not yet published as a
release artifact.

The implementation uses reflection instead of generated Java message and
service classes. Dynamic clients and servers can also communicate with
protobuf-compatible peers written in other languages.

## Requirements

- JDK 17 or newer; all published modules use Java 17 source and bytecode
- Maven 3.9 or newer

Install the pinned development tools with [mise](https://mise.jdx.dev/), then
run the standard checks:

```shell
mise trust
mise install
just check
```

Development pins JDK 21 and Maven 3.10.2. Core compatibility is exercised on
JDK 17, 21, and 25.

The Maven reactor is rooted at `dynamic-grpc-parent/pom.xml`. Until artifacts
are published, install the current snapshot locally with:

```shell
mvn -f dynamic-grpc-parent/pom.xml install
```

## Compatibility

| Area | Supported baseline | Tested compatibility | Policy |
| --- | --- | --- | --- |
| Java | Java 17 source and bytecode | JDK 17, 21, and 25 | One Java 17 artifact runs on supported newer JDKs |
| Maven | Maven 3.9 | Maven 3.10.2 | Maven 4 is not yet a supported build tool |
| protobuf | `protobuf-java` and `protoc` 4.36.2 | 4.36.2 | Runtime and compiler remain aligned |
| gRPC Java | 1.84.1 | 1.84.1 | The runtime remains aligned with the Spring Boot-managed version |
| Spring adapter | Spring Boot 4.1, Framework 7.0, and Spring gRPC 1.1 | Boot 4.1.3 with Framework 7.0.11 and Boot 4.2.0 with Framework 7.1.0; Spring gRPC 1.1.2 on both | Boot 4.1 remains the build baseline; Boot 4.2 is a forward-compatibility CI target |

The Spring adapter does not support Spring Boot 3.x. Plain Java consumers use
only the Java, protobuf, and gRPC rows; they do not inherit Spring compatibility
constraints.

## Modules

| Module | Purpose |
| --- | --- |
| `dynamic-grpc-annotations` | Message, field, service, RPC, and protobuf scalar annotations |
| `dynamic-grpc` | Spring-free runtime message mapping and service binding |
| `dynamic-grpc-spring` | Optional Spring Boot client registration and server discovery |
| `dynamic-grpc-test-fixtures` | Shared annotated messages, services, and generated protobuf fixtures |
| `dynamic-grpc-perf-test` | Generated-versus-dynamic service performance harness |
| `dynamic-grpc-parent` | Reactor and shared build configuration |

Plain Java applications consume `dynamic-grpc`; it already depends on
`dynamic-grpc-annotations`. Spring Boot applications consume
`dynamic-grpc-spring`, which brings in the core library and the current Spring
gRPC starter.

## Annotated messages

A mapped message is a public class with an accessible no-argument constructor.
Annotate the class with `@ProtoMessage`. Without a `ProtoSchema`, give each
mapped field its protobuf number:

```java
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;

@ProtoMessage
public class Greeting {
    @ProtoField(1)
    private String text;

    public Greeting() {
    }
}
```

The mapper reads and writes fields reflectively, including private fields.
When binding a server request or client response, it checks that mapped fields
can be assigned, including fields of nested messages. Static or final fields
are rejected, even if a final collection has a mutable initializer. Final
fields are allowed when only serializing a client request or server response.
`@ProtoMessage(url = "...")` can provide the type name used after the standard
`type.googleapis.com/` prefix. A value already beginning with that exact
prefix is retained; every other value receives the prefix. When `url` is
empty, the mapper uses the fully qualified Java class name after the prefix.

### Field mappings

With a `ProtoSchema`, you can omit `@ProtoField` when the Java and protobuf
names match exactly or differ only by `snake_case` and `camelCase` in either
direction. For example, `private String displayName;` maps to `display_name`
using the descriptor's number, not declaration order. As in generated Java,
letters after digits are capitalized (`version42name` becomes `version42Name`).
An explicit `@ProtoField` always wins. If multiple names match, even an exact match needs an explicit
number to disambiguate it.

Every ordinary declared field must match. Mark Java-only state `transient` to
exclude it. Static, synthetic and `UnknownFieldSet` fields are also excluded
from name matching. Scalar encoding, `@OneOf` and `@Any` rules still apply.

The current implementation supports:

- `int`/`Integer`, `long`/`Long`, `boolean`/`Boolean`, `float`/`Float`,
  `double`/`Double`, and `String`
- `byte[]`, protobuf `ByteString`, and `java.nio.ByteBuffer` for protobuf `bytes`
- Java enums mapped by protobuf descriptor name and number
- nested `@ProtoMessage` classes
- repeated fields mapped to `List<T>`, `Set<T>`, or Java arrays
- protobuf maps mapped to `Map<K, V>`
- packed repeated scalar fields
- protobuf `oneof` groups
- protobuf `Any` values

Java numeric types default to the standard protobuf encodings. Apply these
annotations when a different wire encoding is required:

| Java type | Annotations |
| --- | --- |
| `int` / `Integer` | `@UInt32`, `@SInt32`, `@Fixed32`, `@SFixed32` |
| `long` / `Long` | `@UInt64`, `@SInt64`, `@Fixed64`, `@SFixed64` |

The scalar annotations can also be applied to `List` or `Set` element types, array
fields, and map key or value types:

```java
@ProtoField(2)
private List<@UInt32 Integer> identifiers;

@ProtoField(3)
private Map<String, @SInt64 Long> counters;

@ProtoField(4)
@Fixed32
private int[] samples;

@ProtoField(5)
private Set<@UInt32 Integer> uniqueIdentifiers;
```

For immutable bytes, use `com.google.protobuf.ByteString`. The mapper reads and
writes it through protobuf's native API without an intermediate `byte[]` conversion.
Parsing a `ByteBuffer` copies the payload into independent storage and returns a
read-only buffer positioned at zero. Serialization writes only the bytes from
`position()` up to `limit()`, leaving the position, limit and mark unchanged.
Keep the buffer's contents and range stable until serialization finishes.

Absent binary fields keep their Java initializer (normally `null`). Empty
`ByteString` values and buffers with no remaining bytes are omitted for ordinary
singular fields, but retained as repeated elements or selected `oneof` values.

Repeated arrays may use primitive or reference component types, including enum
and mapped message components.
Parsing preserves wire order and duplicates, then assigns one fixed-length
array. Serialization reads elements in array index order. An absent repeated
field leaves the Java field at its default, normally `null`; `null` and empty
arrays both serialize without field values.

When a field needs mutable storage, the parser uses its resolved declaration:

| Java declaration | Parser-created storage | Order |
| --- | --- | --- |
| `List`, `ArrayList` | `ArrayList` | Wire order, including duplicates |
| `LinkedList` | `LinkedList` | Wire order, including duplicates |
| `Map`, `HashMap` | `HashMap` | Unspecified |
| `LinkedHashMap` | `LinkedHashMap` | First insertion of each key |
| `SortedMap`, `NavigableMap`, `TreeMap` | `TreeMap` | Natural Java key order |

Sorted maps require `String`, `Boolean`, `Integer` or `Long` keys, including
the corresponding protobuf integer encodings. An initialized sorted map
retains its comparator, even when copied. Keys must be mutually comparable;
do not use null keys. Omitted wire keys use the protobuf default (`""`,
`false` or zero). Concurrent maps and incompatible declarations fail at
binding, before any initializer runs.

Decoding appends to existing lists and puts entries into existing maps,
replacing values for matching keys. Mutable initializers keep their identity.
If `add` or `put` throws `UnsupportedOperationException`, the parser copies
the contents into mutable storage on that message and retries once. For
example, `List.of(10)` followed by wire values `20, 30` becomes `[10, 20, 30]`.
Absent fields and empty packed blocks leave initializers untouched. Custom
collections that mutate before throwing are not supported.

Repeated sets parse into mutable `LinkedHashSet` instances. The first occurrence
of each value determines iteration order, later equal values are discarded, and
serialization follows the set's iteration order. Duplicate detection uses each
element's `equals` and `hashCode`; mapped message objects without value-based
overrides compare by identity. Supported fields are `Set` declarations or
subtypes that can accept an assigned `LinkedHashSet`. Sorted, concurrent,
immutable, and incompatible custom declaration types fail during mapper
construction, including when no `ProtoSchema` is configured.

On the first decoded element, the parser reuses an existing `LinkedHashSet` or
copies the initial values into one in iteration order. An absent field or an
empty packed block leaves the Java initializer untouched, just as for lists
and arrays. `null` and empty sets serialize without field values.

`Set<byte[]>` is unsupported because Java arrays use identity equality and
therefore cannot collapse equal protobuf `bytes` values. Use `Set<ByteString>`
for content-based equality, or `List<byte[]>` or `byte[][]` to keep duplicates.

Using enum values requires a `ProtoSchema`. Java constant names map directly
to protobuf enum value names, so ordinary mappings need no enum annotation.
Apply `@ProtoEnumName("PROTOBUF_NAME")` only when a Java constant intentionally
uses a different name. Protobuf aliases are supported; when several Java
constants map to one number, parsing chooses the first Java constant in
declaration order. A numeric value with no Java mapping fails with
`InvalidProtocolBufferException`.

### `oneof`

Use the same non-blank `@OneOf` name on every member of a protobuf `oneof`.
Members must use nullable Java types so an unset member can be distinguished
from its protobuf default:

```java
@ProtoField(4)
@OneOf(name = "payload")
private String text;

@ProtoField(5)
@OneOf(name = "payload")
private Greeting greeting;
```

### `Any`

Annotate singular concrete mapped message fields with `@Any`. Several Java fields may
share the same protobuf field number when their mapped type URLs identify the
possible `Any` payloads:

```java
@ProtoField(6)
@Any
private FirstPayload firstPayload;

@ProtoField(6)
@Any
private SecondPayload secondPayload;
```

### Unknown fields

The parser skips unmapped fields unless the Java message has a place to
retain them. For a proxy or read-modify-write service, declare one field on
each `@ProtoMessage` that needs to forward unknown values:

```java
private com.google.protobuf.UnknownFieldSet unknownFields;
```

The field name doesn't matter and no `ProtoSchema` is required. Inference
ignores static, final, transient, synthetic and `@ProtoField` members. If
multiple fields qualify, mark one with `@ProtoUnknownFields` to disambiguate.
The selected field has no number. Parsing assigns an empty set if nothing was retained.
Writing a `null` or empty set emits nothing. When constructing a new response
rather than editing the parsed object, copy the set if you want to forward it.

A decoded `@Any` payload can preserve its own unknown fields, not extra fields
on the enclosing `Any` envelope. Opaque `Any` payloads keep their original
bytes even after `getValue(...)`. Preservation does not relax schema validation
or unknown enum-number checks. Forward the original bytes if exact field
ordering or byte-for-byte replay matters.

## Annotated services

Annotate a service class and its RPC methods:

```java
import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import io.grpc.stub.StreamObserver;

@GrpcService(name = "example.GreetingService")
public class GreetingService {
    @GrpcMethod(name = "Greet")
    public void greet(Greeting request, StreamObserver<Greeting> responses) {
        responses.onNext(request);
        responses.onCompleted();
    }
}
```

Alternatively, put the wire contract in a shared library and keep the
implementation free of gRPC annotations:

```java
@GrpcService(name = "example.GreetingService")
public interface GreetingContract {
    @GrpcMethod
    void greet(Greeting request, StreamObserver<Greeting> responses);
}

public class GreetingService implements GreetingContract {
    @Override
    public void greet(Greeting request, StreamObserver<Greeting> responses) {
        responses.onNext(request);
        responses.onCompleted();
    }
}
```

Pass the implementation to `createBindableService` or register it as a Spring
bean. The default service name comes from the annotated interface, even if a
superclass implements it. Public instance RPCs inherited through a diamond
count once. A more specific interface declaration replaces the parent method;
annotate the override to expose it. Binding rejects competing parent RPCs,
multiple `@GrpcService` interfaces, and gRPC annotations on the implementation
when a shared contract is present.

`@GrpcMethod` defaults to `MethodType.UNARY`. The binding implementation
supports all four gRPC method types with these Java signatures:

| Method type | Java signature |
| --- | --- |
| `UNARY` | `void method(Request, StreamObserver<Response>)` |
| `SERVER_STREAMING` | `void method(Request, StreamObserver<Response>)` |
| `CLIENT_STREAMING` | `StreamObserver<Request> method(StreamObserver<Response>)` |
| `BIDI_STREAMING` | `StreamObserver<Request> method(StreamObserver<Response>)` |

Server streams send zero or more responses before `onCompleted()`. Return a
fresh request observer per client or bidirectional stream. Client streaming
returns one final response; bidirectional calls can respond between requests.

## Plain Java usage

`com.gerardnantel.grpc.mapper.ProtoMapper` creates an
`io.grpc.BindableService` from an annotated service instance. A server
transport must also be present; the current gRPC baseline can use Netty:

```xml
<dependency>
    <groupId>com.gerardnantel</groupId>
    <artifactId>dynamic-grpc</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
<dependency>
    <groupId>io.grpc</groupId>
    <artifactId>grpc-netty</artifactId>
    <version>1.84.1</version>
</dependency>
```

Create and register the service:

```java
GreetingService greetingService = new GreetingService();
ProtoMapper mapper = new ProtoMapper();
BindableService bindableService = mapper.createBindableService(greetingService);

Server server = ServerBuilder.forPort(9090)
        .addService(bindableService)
        .build()
        .start();
```

The application owns the gRPC server lifecycle. The core library has no Spring
runtime dependency, and this call path is verified by an executable test that
starts and calls a Netty-backed service without a Spring application context.

### Observer clients

Declare an independent interface for the RPCs you need, or use a shared
`@GrpcService` interface such as `GreetingContract` above. Use exactly one
of the two annotations. No server implementation or generated stub is needed.

```java
import com.gerardnantel.grpc.GrpcClient;
import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.MethodType;
import io.grpc.stub.StreamObserver;

@GrpcClient(name = "example.GreetingService")
public interface GreetingClient {
    @GrpcMethod
    void greet(Greeting request, StreamObserver<Greeting> responses);

    @GrpcMethod(type = MethodType.SERVER_STREAMING)
    void watch(Greeting request, StreamObserver<Greeting> responses);

    @GrpcMethod(type = MethodType.CLIENT_STREAMING)
    StreamObserver<Greeting> collect(StreamObserver<Greeting> responses);

    @GrpcMethod(type = MethodType.BIDI_STREAMING)
    StreamObserver<Greeting> chat(StreamObserver<Greeting> responses);
}
```

Given an `io.grpc.Channel`, a request and a `StreamObserver<Greeting>`:

```java
GreetingClient client = mapper.createClient(GreetingClient.class, channel);
client.greet(request, responses);
```

Binding validates the interface without contacting the server. Each public
instance method must declare an `@GrpcMethod` with the corresponding signature above
and concrete `@ProtoMessage` types. By default `greet` calls `Greet`; use
`@GrpcMethod(name = "...")` to override the RPC name. A `ProtoSchema` checks
only the RPCs declared by the client, not every RPC offered by the server.

Each invocation starts an independent asynchronous call. Give each call a
fresh response observer. `watch` can deliver zero or more replies. `collect`
and `chat` return a request observer for sending messages on that call:

```java
StreamObserver<Greeting> requests = client.chat(chatResponses);
requests.onNext(firstGreeting);
requests.onNext(secondGreeting);
requests.onCompleted();
```

`requests.onCompleted()` closes only the sending side. `collect` returns one
reply after this half-close; `chat` can deliver replies between writes or
after half-close. Serialize writes to each request observer and stop writing
after completion or failure. To abort a request stream, call `requests.onError(cause)`.
For explicit cancellation or flow control, pass a gRPC `ClientResponseObserver`
and retain the `ClientCallStreamObserver` supplied to `beforeStart`.

The response observer's `onCompleted()` or `onError()` ends the call.
The application owns the channel; keep it open until calls finish and shut
down any `ManagedChannel` you created when it is no longer needed.

### Blocking clients

On an independent `@GrpcClient`, the Java signature selects the calling style.
Use a single request parameter and return the response for unary calls or
`java.util.Iterator<Response>` for server streams. Distinct RPCs can mix
blocking and observer signatures. Shared `@GrpcService` interfaces still use
observer signatures only.

```java
@GrpcClient(name = "example.GreetingService")
public interface BlockingGreetingClient {
    @GrpcMethod
    Greeting greet(Greeting request);

    @GrpcMethod(type = MethodType.SERVER_STREAMING)
    java.util.Iterator<Greeting> watch(Greeting request);
}
```

`greet` waits on the calling thread. `watch` starts the RPC immediately;
`hasNext()` and `next()` wait for replies as needed. Consume the iterator on
one thread. A failed RPC throws `io.grpc.StatusRuntimeException` on the unary
call or during iteration, possibly after some replies have been delivered.

An iterator has no `close()` method. If you may stop early, start the call
inside a cancellable gRPC context. Closing the context cancels the unfinished
stream without shutting down the shared channel:

```java
var client = mapper.createClient(BlockingGreetingClient.class, channel);
try (var context = io.grpc.Context.current().withCancellation()) {
    var replies = context.call(() -> client.watch(request));
    if (replies.hasNext()) {
        handleFirst(replies.next());
    }
}
```

Blocking calls work on Java 17. On Java 21 or later, the application can
choose a virtual thread without changing the interface or the mapper:

```java
Thread worker = Thread.startVirtualThread(() -> handle(client.greet(request)));
worker.join();
```

### Nonblocking unary clients

An independent `@GrpcClient` can return `CompletableFuture<Response>` from a
unary method. Declare the concrete response type, not a raw future, wildcard
or `CompletionStage`. Other RPCs on the same interface can use blocking or
observer signatures.

```java
import java.util.concurrent.CompletableFuture;

@GrpcClient(name = "example.GreetingService")
public interface AsyncGreetingClient {
    @GrpcMethod
    CompletableFuture<Greeting> greet(Greeting request);
}
```

```java
var client = mapper.createClient(AsyncGreetingClient.class, channel);
var call = client.greet(request);
var handled = call.thenAccept(this::handleGreeting);
```

The method starts the RPC without waiting for a reply. The future completes
with the response only after the call succeeds. A gRPC error, including
server-side cancellation, completes it exceptionally with the original
`StatusRuntimeException`. `get()` and `join()` wrap that failure.

To stop an outstanding RPC, cancel the **original** future with `call.cancel(false)`,
not a dependent stage such as `handled`. Local cancellation yields
`CancellationException` and leaves the channel and other calls open.
Non-async continuations may run on the gRPC callback thread; use an async
stage with your own executor for blocking work.

### Optional schema validation

Pass a `ProtoSchema` to `ProtoMapper` to validate annotated services before a
`BindableService` is returned:

```java
ProtoSchema schema = ProtoSchema.loadResource(
        GreetingService.class,
        "/META-INF/protobuf/application.binpb");
ProtoMapper mapper = new ProtoMapper(schema);
BindableService bindableService = mapper.createBindableService(
        new GreetingService());
```

`new ProtoMapper()` can bind services whose messages declare enum fields, but
parsing or serializing an enum value requires `new ProtoMapper(schema)`.
Schema-free mapping never falls back to Java ordinals.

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

### Java modules

Classpath consumers and applications in the unnamed module need no JPMS
configuration. Named-module consumers require the core module and open mapped
message packages for reflective construction and field access:

```java
module example.application {
    requires com.gerardnantel.grpc;

    opens example.messages to com.gerardnantel.grpc;
    opens example.services to com.gerardnantel.grpc;
}
```

Open every package containing mapped message fields or annotated service
methods so the mapper can perform reflective construction, field access, and
method invocation. The core module exports only `com.gerardnantel.grpc.mapper` and
`com.gerardnantel.grpc.protobuf`. Annotation types remain in the transitive
`com.gerardnantel.grpc.annotations` module. Parser, serializer, metadata, and
service implementation packages are not exported.

## Spring Boot usage

The Spring adapter supports Spring Boot 4.1 as its baseline and is tested
against Spring Boot 4.2. Add `dynamic-grpc-spring` for the core runtime,
Boot's gRPC server starter and gRPC client auto-configuration.

Use Spring's `@ImportGrpcClients` with `DynamicGrpcStubFactory` to inject
independent or shared clients on named channels. See [Spring clients](docs/spring-clients.md)
for client-only applications, qualifiers, schema validation and custom beans.

### Server discovery

`dynamic-grpc-spring` registers `ProtoMapperAutoConfiguration` through
Boot's auto-configuration imports. A Spring bean annotated with `@GrpcService`
or implementing a shared service interface is registered before Boot configures
the server. Dynamic client proxies are excluded:

```java
@Configuration
class GreetingConfiguration {
    @Bean
    GreetingService greetingService() {
        return new GreetingService();
    }
}
```

No separate mapper bean or manual `BindableService` registration is required.

To enable validation, declare a `ProtoSchema` bean. The adapter uses it while
discovering annotated services, before Spring gRPC exposes them:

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

Schema validation checks the full protobuf service name, methods in both
directions, duplicate Java RPC mappings, client/server streaming flags, and
the complete request and response message graphs. One failure reports all
mismatches that can be evaluated for the resolved service. A missing service
descriptor stops validation because no RPC descriptors are available.
Validation checks that Java enum names or `@ProtoEnumName` overrides resolve to
descriptor values. Protobuf values without Java constants remain valid schema
values and fail with `InvalidProtocolBufferException` only when parsed.

## Current limitations

The current code and executable tests establish these limitations:

- Repeated Java fields support `List`, insertion-ordered `Set` mappings, and
  one-dimensional arrays. Arbitrary custom collection factories, nested
  collections, and nested arrays other than `byte[][]` are not supported. Additional
  collection shapes are tracked by
  [#55](https://github.com/gnantel/dynamic-grpc/issues/55).
- Extension parsing always uses an empty extension registry. Configuration is
  tracked by [#56](https://github.com/gnantel/dynamic-grpc/issues/56).
- Client-streaming and bidirectional calls require observers. Futures are
  supported only for unary calls. See
  [#59](https://github.com/gnantel/dynamic-grpc/issues/59).
## Roadmap

Modernization and feature work are tracked in
[#6: Modernize dynamic-grpc and complete its supported gRPC surface](https://github.com/gnantel/dynamic-grpc/issues/6).
The README documents only behavior that exists in the current code.
