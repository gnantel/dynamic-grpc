# dynamic-grpc

Maps annotated Java classes to dynamic gRPC services and protobuf messages.

## Setup

- Install the pinned tools: `mise trust && mise install`
- Install the Git hooks: `mise exec -- lefthook install`
- The build uses JDK 21 while Maven targets Java 8 bytecode.
- The Maven reactor root is `dynamic-grpc-parent/pom.xml`.

## Commands

- Format Java sources: `just fmt`
- Check formatting and compile production and test sources with static analysis: `just lint`
- Run the full test suite: `just test`
- Lint and test: `just check`

Agents format each edited Java file and run `just lint` before finishing a turn.

## Java formatting

- The pinned standalone IntelliJ formatter uses `java-format/intellij-java-style.xml`.
- Import that file in IntelliJ through **Settings > Editor > Code Style > Java > Manage > Import Scheme > IntelliJ IDEA code style XML**.
- Use `just fmt` for the whole repository or `java-format/format-java.sh <files>` for selected files.

## Modules

- `dynamic-grpc-annotations`: annotations and protobuf scalar wrapper types used by library consumers
- `dynamic-grpc`: dynamic message mapping, service binding, and optional Spring Boot integration
- `dynamic-grpc-test-fixtures`: annotated Java messages, generated protobuf types, and shared test support
- `dynamic-grpc-test`: Spring Boot integration tests
- `dynamic-grpc-perf-test`: generated-versus-dynamic service performance harness
- `dynamic-grpc-parent`: reactor, dependency management, and shared build configuration

Production and test packages use the `com.gerardnantel.grpc` namespace.
