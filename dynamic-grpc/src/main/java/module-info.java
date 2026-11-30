/**
 * Declares the plain-Java dynamic-grpc runtime API.
 */
module com.gerardnantel.grpc {
    requires transitive com.gerardnantel.grpc.annotations;
    requires transitive com.google.protobuf;
    requires transitive io.grpc;
    requires io.grpc.stub;
    requires com.google.common;
    requires org.apache.commons.lang3;

    exports com.gerardnantel.grpc.mapper;
    exports com.gerardnantel.grpc.protobuf;
}
