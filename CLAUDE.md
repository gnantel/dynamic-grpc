# dynamic-grpc

Maps annotated Java classes to dynamic gRPC services and protobuf messages.

## Setup

- Install the pinned tools: `mise trust && mise install`
- The build uses JDK 21 while Maven targets Java 8 bytecode.
- The Maven reactor root is `dynamic-grpc-parent/pom.xml`.

## Commands

- Compile production and test sources: `just lint`
- Run the full test suite: `just test`
- Compile and test: `just check`

Java formatting is not configured yet.

## Modules

- `dynamic-grpc-annotations`: annotations and protobuf scalar wrapper types used by library consumers
- `dynamic-grpc`: dynamic message mapping, service binding, and optional Spring Boot integration
- `dynamic-grpc-test`: generated protobuf fixtures and integration tests shared by the reactor
- `dynamic-grpc-perf-test`: generated-versus-dynamic service performance harness
- `dynamic-grpc-parent`: reactor, dependency management, and shared build configuration

Production and test packages use the `com.gerardnantel.grpc` namespace.
