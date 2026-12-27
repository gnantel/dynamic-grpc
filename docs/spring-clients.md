# Spring clients

Add `dynamic-grpc-spring` to a Spring Boot application. Use an independent
`@GrpcClient` interface or the same `@GrpcService` interface as the server.
The [plain Java examples](../README.md#observer-clients) describe the supported
method signatures. The contract names the protobuf service, not its endpoint.

## Import clients on a named channel

```java
import com.gerardnantel.grpc.spring.DynamicGrpcStubFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.grpc.client.ImportGrpcClients;

@Configuration(proxyBeanMethods = false)
@ImportGrpcClients(
        target = "greetings",
        types = {GreetingClient.class, GreetingContract.class},
        prefix = "remote",
        factory = DynamicGrpcStubFactory.class)
class GreetingClientConfiguration {
}
```

`target` selects a Spring gRPC channel. `types` lists the interfaces to
register explicitly. Use one type if only one contract is needed. Configure
the channel in `application.properties`:

```properties
spring.grpc.client.channel.greetings.target=localhost:9090
```

For a **client-only application**, also set `spring.grpc.server.enabled=false`.
This disables the local server, not client registration. Spring owns the
channel and its shutdown; do not close it after a call.

## Inject a shared contract

The prefix above produces `remoteGreetingClient` and `remoteGreetingContract`.
Without a prefix, Spring uses the uncapitalized interface name. If the local
implementation also implements `GreetingContract`, qualify the remote bean:

```java
@Service
class GreetingConsumer {
    private final GreetingContract remote;

    GreetingConsumer(@Qualifier("remoteGreetingContract") GreetingContract remote) {
        this.remote = remote;
    }
}
```

Only the implementation is exported as a server. The client can point at a
different server even when both beans implement the same interface.

## Schema and overrides

The default client `ProtoMapper` uses the optional [ProtoSchema bean](schema-validation.md#spring-boot).
When Spring resolves an imported client, the mapper checks its declared RPCs;
the client does not have to cover every RPC in the service. An application
`ProtoMapper` bean takes precedence and controls its own schema configuration.

For custom wiring, omit the import for that interface and declare a bean
instead. Spring still manages the channel:

```java
@Bean
GreetingClient greetingClient(ProtoMapper mapper, GrpcChannelFactory channels) {
    return mapper.createClient(GreetingClient.class, channels.createChannel("greetings"));
}
```

`GrpcChannelFactory` is in `org.springframework.grpc.client`. The `@Bean`
method name is the qualifier for this client.
