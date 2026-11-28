# dynamic-grpc

Library for dynamically mapping Java classes to gRPC services and messages.

# Usage

TODO: details coming soon. Trying to get an initial version ready first.

# Missing Features

To be done imminently:
* Mapping repeated fields to arrays or any collection in general, but not just Java Lists
* Extensions and the extension registry
* Any
* one-of
* unknown fields

To be done later:
* Extensions and the extension registry
* Validation from proto schema
* Validation for incompatible field member types such as nested collections that are not supported by protobufs
* Inference from proto schema using field and message names and packages. There would be no need for annotations
  unless names do not match.
* Performance improvements. Initial testing shows that we can make small improvements.  Currently the library is 5 nanoseconds slower than generated code, per request, on a fast machine.  No significant effort was made so far to profile or optimize the code.
* Augment integration tests to include streaming methods
* Support creating clients (not only services)
* Specific unit tests for all classes (not just relying on integration tests since the specific unit tests can catch corner cases and make it easier to understand what went wrong in the integration test).
