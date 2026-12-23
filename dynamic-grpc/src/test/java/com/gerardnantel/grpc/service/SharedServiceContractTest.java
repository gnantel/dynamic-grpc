package com.gerardnantel.grpc.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.gerardnantel.grpc.service.ServiceSchemaValidatorFixture.CompatibleRequest;
import com.gerardnantel.grpc.service.ServiceSchemaValidatorFixture.CompatibleResponse;
import io.grpc.stub.StreamObserver;
import org.apache.commons.lang3.StringUtils;
import org.junit.Test;

/** Checks that only the shared contract determines RPC identity, regardless of how the server inherits it. */
public class SharedServiceContractTest {
    private final ProtoMapper mapper = new ProtoMapper();

    @Test
    public void bindsDiamondOnceThroughSuperclassUsingContractName() {
        var definition = mapper.createBindableService(new EchoServer()).bindService();
        String name = StringUtils.capitalize(Echo.class.getName());
        assertEquals(name, definition.getServiceDescriptor().getName());
        assertEquals(1, definition.getMethods().size());
        assertEquals(name + "/Call", definition.getMethods().iterator().next().getMethodDescriptor().getFullMethodName());
    }

    @Test
    public void usesMostSpecificRpcDeclaration() {
        RenamedEcho service = (request, responses) -> responses.onCompleted();
        var definition = mapper.createBindableService(service).bindService();
        assertEquals(1, definition.getMethods().size());
        assertEquals("example.Echo/Repeat", definition.getMethods().iterator().next().getMethodDescriptor().getFullMethodName());
    }

    @Test
    public void rejectsMultipleServiceContracts() {
        assertRejected(new MultipleServices(), "multiple @GrpcService", Echo.class.getName(), OtherService.class.getName());
    }

    private void assertRejected(Object server, String... expected) {
        var failure = assertThrows(IllegalArgumentException.class, () -> mapper.createBindableService(server));
        for (String detail : expected) {
            assertTrue(failure.getMessage(), failure.getMessage().contains(detail));
        }
    }

    @Test
    public void rejectsConcreteServiceAnnotation() {
        assertRejected(new MixedService(), "@GrpcService", MixedService.class.getName(), Echo.class.getName());
    }

    @Test
    public void rejectsRepeatedMethodAnnotationOnImplementation() {
        assertRejected(new MixedMethod(), "@GrpcMethod", "call", Echo.class.getName());
    }

    @Test
    public void rejectsUnrelatedParentsMappingOneSignatureDifferently() {
        ConflictingEcho service = (request, responses) -> responses.onCompleted();
        assertRejected(service, "Conflicting RPC", Operation.class.getName(), OtherOperation.class.getName());
    }

    @Test
    public void rejectsDifferentMethodsSharingOneWireNameWithoutSchema() {
        assertRejected(new DuplicateServer(), "Conflicting RPC", "/Call", "repeat", "call");
    }

    private interface Operation {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void call(CompatibleRequest request, StreamObserver<CompatibleResponse> responses);
    }

    private interface Left extends Operation {
    }

    private interface Right extends Operation {
    }

    @GrpcService
    private interface Echo extends Left, Right {
    }

    private abstract static class BaseServer implements Echo {
        @Override
        public void call(CompatibleRequest request, StreamObserver<CompatibleResponse> responses) {
            responses.onCompleted();
        }
    }

    private static class EchoServer extends BaseServer {
    }

    @GrpcService(name = "example.Echo")
    private interface RenamedEcho extends Operation {
        @Override
        @GrpcMethod(name = "Repeat")
        void call(CompatibleRequest request, StreamObserver<CompatibleResponse> responses);
    }

    @GrpcService
    private interface OtherService extends Operation {
    }

    private static class MultipleServices extends BaseServer implements OtherService {
    }

    @GrpcService
    private static class MixedService extends BaseServer {
    }

    private static class MixedMethod extends BaseServer {
        @Override
        @GrpcMethod
        public void call(CompatibleRequest request, StreamObserver<CompatibleResponse> responses) {
            responses.onCompleted();
        }
    }

    private interface OtherOperation<Request> {
        @GrpcMethod(name = "Other")
        @SuppressWarnings("UnusedMethod")
        void call(Request request, StreamObserver<CompatibleResponse> responses);
    }

    @GrpcService
    private interface ConflictingEcho extends Operation, OtherOperation<CompatibleRequest> {
    }

    @GrpcService
    private interface Duplicate extends Operation {
        @GrpcMethod(name = "Call")
        @SuppressWarnings("UnusedMethod")
        void repeat(CompatibleRequest request, StreamObserver<CompatibleResponse> responses);
    }

    private static class DuplicateServer implements Duplicate {
        @Override
        public void call(CompatibleRequest request, StreamObserver<CompatibleResponse> responses) {
            responses.onCompleted();
        }

        @Override
        public void repeat(CompatibleRequest request, StreamObserver<CompatibleResponse> responses) {
            responses.onCompleted();
        }
    }
}
