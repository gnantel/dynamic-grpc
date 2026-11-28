# Defines the standard Maven lint, test, and check commands.
parent_pom := "dynamic-grpc-parent/pom.xml"
maven := "mvn -B -f " + parent_pom

lint:
    {{maven}} -q test-compile

test:
    {{maven}} -q test

check: lint test
