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

check: lint test
