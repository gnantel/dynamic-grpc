package com.gerardnantel.grpc.moduletest;

import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.ProtoConstructor;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.gerardnantel.grpc.moduletest.closed.InaccessibleMessage;
import io.grpc.stub.StreamObserver;
import org.junit.Test;

/** Verifies explicit constructor declarations fail binding before they can enter the shared mapper registry. */
@SuppressWarnings({"UnusedMethod", "UnusedVariable"})
public class ExplicitConstructorValidationTest {
    @Test
    public void rejectsInvalidMappingsAndRecoversAfterFailedBinding() {
        ProtoMapper mapper = new ProtoMapper();
        assertRejected(mapper, duplicateService(), "duplicates");
        assertRejected(mapper, missingService(), "missing protobuf field #2");
        assertRejected(mapper, unnumberedService(), "must declare @ProtoField");
        assertRejected(mapper, incompatibleService(), "mapped field has type");
        assertRejected(mapper, incompleteService(), "has no parameter mapped");
        assertRejected(mapper, ambiguousService(), "multiple @ProtoConstructor");
        assertRejected(mapper, abstractService(), "requires a concrete class");
        assertRejected(mapper, noSelectionService(), "final field");
        assertRejected(mapper, invalidResponseService(), "has no parameter mapped");
        assertRejected(mapper, inaccessibleService(), "open its package to dynamic-grpc");
        mapper.createBindableService(validService());
    }

    private static void assertRejected(ProtoMapper mapper, Object service, String expectedMessageFragment) {
        var failure = assertThrows(IllegalArgumentException.class, () -> mapper.createBindableService(service));
        assertTrue(failure.getMessage(), failure.getMessage().contains(expectedMessageFragment));
    }

    private static DuplicateService duplicateService() {
        return (request, responses) -> responses.onCompleted();
    }

    private static MissingService missingService() {
        return (request, responses) -> responses.onCompleted();
    }

    private static IncompatibleService incompatibleService() {
        return (request, responses) -> responses.onCompleted();
    }

    private static UnnumberedService unnumberedService() {
        return (request, responses) -> responses.onCompleted();
    }

    private static IncompleteService incompleteService() {
        return (request, responses) -> responses.onCompleted();
    }

    private static AmbiguousService ambiguousService() {
        return (request, responses) -> responses.onCompleted();
    }

    private static NoSelectionService noSelectionService() {
        return (request, responses) -> responses.onCompleted();
    }

    private static AbstractService abstractService() {
        return (request, responses) -> responses.onCompleted();
    }

    private static InvalidResponseService invalidResponseService() {
        return (request, responses) -> responses.onCompleted();
    }

    private static InaccessibleService inaccessibleService() {
        InaccessibleMessage.class
                .getModule()
                .addExports(InaccessibleMessage.class.getPackageName(), ProtoMapper.class.getModule());
        return (request, responses) -> responses.onCompleted();
    }

    private static ValidService validService() {
        return (request, responses) -> responses.onCompleted();
    }

    private interface Echo<Message> {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void echo(Message request, StreamObserver<Message> responses);
    }

    @GrpcService
    private interface DuplicateService extends Echo<Duplicate> {
    }

    @GrpcService
    private interface MissingService extends Echo<Missing> {
    }

    @GrpcService
    private interface IncompatibleService extends Echo<Incompatible> {
    }

    @GrpcService
    private interface UnnumberedService extends Echo<Unnumbered> {
    }

    @GrpcService
    private interface IncompleteService extends Echo<Incomplete> {
    }

    @GrpcService
    private interface AmbiguousService extends Echo<Ambiguous> {
    }

    @GrpcService
    private interface NoSelectionService extends Echo<NoSelection> {
    }

    @GrpcService
    private interface AbstractService extends Echo<AbstractMessage> {
    }

    @GrpcService
    private interface InvalidResponseService {
        @GrpcMethod
        @SuppressWarnings("UnusedMethod")
        void echo(Valid request, StreamObserver<Incomplete> responses);
    }

    @GrpcService
    private interface InaccessibleService extends Echo<InaccessibleMessage> {
    }

    @GrpcService
    private interface ValidService extends Echo<Valid> {
    }

    @ProtoMessage
    private static final class Duplicate {
        @ProtoField(1)
        private final int value;

        @ProtoConstructor
        private Duplicate(@ProtoField(1) int first, @ProtoField(1) int second) {
            value = first + second;
        }
    }

    @ProtoMessage
    private static final class Missing {
        @ProtoField(1)
        private final int value;

        @ProtoConstructor
        private Missing(@ProtoField(2) int value) {
            this.value = value;
        }
    }

    @ProtoMessage
    private static final class Incompatible {
        @ProtoField(1)
        private final int value;

        @ProtoConstructor
        private Incompatible(@ProtoField(1) long value) {
            this.value = (int) value;
        }
    }

    @ProtoMessage
    private static final class Unnumbered {
        @ProtoField(1)
        private final int value;

        @ProtoConstructor
        private Unnumbered(int value) {
            this.value = value;
        }
    }

    @ProtoMessage
    private static final class Incomplete {
        @ProtoField(1)
        private final int first;
        @ProtoField(2)
        private final int second = 0;

        @ProtoConstructor
        private Incomplete(@ProtoField(1) int first) {
            this.first = first;
        }
    }

    @ProtoMessage
    private static final class Ambiguous {
        @ProtoField(1)
        private final int value;

        @ProtoConstructor
        private Ambiguous(@ProtoField(1) int value) {
            this.value = value;
        }

        @ProtoConstructor
        private Ambiguous(@ProtoField(1) Integer value) {
            this.value = value;
        }
    }

    @ProtoMessage
    private static final class NoSelection {
        @ProtoField(1)
        private final int value = 0;
    }

    @ProtoMessage
    private abstract static class AbstractMessage {
        @ProtoField(1)
        private final int value;

        @ProtoConstructor
        private AbstractMessage(@ProtoField(1) int value) {
            this.value = value;
        }
    }

    @ProtoMessage
    private static final class Valid {
        @ProtoField(1)
        private final int value;

        @ProtoConstructor
        private Valid(@ProtoField(1) int value) {
            this.value = value;
        }
    }
}
