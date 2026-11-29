# Defines the standard Maven lint, test, and check commands.
parent_pom := "dynamic-grpc-parent/pom.xml"
maven := "mvn -B -f " + parent_pom

fmt:
    java-format/format-java.sh .

lint:
    ast-grep scan
    {{maven}} -q test-compile

test:
    {{maven}} -q -Dskip.java.format=true test

check: lint test
