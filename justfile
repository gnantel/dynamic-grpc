# Defines the standard Maven lint, test, and check commands.
parent_pom := "dynamic-grpc-parent/pom.xml"
maven := "mvn -B -f " + parent_pom

fmt:
    {{maven}} -q spotless:apply

lint:
    ast-grep scan
    {{maven}} -q spotless:check test-compile

test:
    {{maven}} -q test

test-core:
    {{maven}} -q -pl ../dynamic-grpc-annotations,../dynamic-grpc,../dynamic-grpc-test-fixtures -am test

test-spring-boot-4-2:
    {{maven}} -q -Pspring-boot-4.2-compatibility -pl ../dynamic-grpc-spring -am test

test-grpc-1-86:
    {{maven}} -q -Pgrpc-1.86-compatibility test

test-spring-boot-4-2-grpc-1-86:
    {{maven}} -q -Pspring-boot-4.2-compatibility,grpc-1.86-compatibility -pl ../dynamic-grpc-spring -am test

check: lint test
