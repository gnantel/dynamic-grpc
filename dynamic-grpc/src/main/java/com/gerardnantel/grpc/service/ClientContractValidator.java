package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.message.ClientMessageValidator;
import io.grpc.stub.StreamObserver;
import java.lang.reflect.Method;
import org.apache.commons.lang3.Validate;

/** Checks the client argument layout before shared method discovery resolves the request and response message types. */
final class ClientContractValidator {
    private ClientContractValidator() {
    }

    static void validate(Class<?> type) {
        Validate.isTrue(type.isInterface(), "Expected a client interface, got %s", type);
        if (type.isSealed() || type.isHidden()) {
            throw new IllegalArgumentException("Cannot proxy sealed or hidden client interface " + type.getName());
        }
    }

    static void validateMethod(Method method, GrpcMethod rpc) {
        Validate.isTrue(rpc != null, "Missing @GrpcMethod on %s", method);
        switch (rpc.type()) {
            case UNARY, SERVER_STREAMING -> Validate.isTrue(
                    hasResponseObserver(method, 2),
                    "Expected void method(Request, StreamObserver<Response>): %s",
                    method
            );
            case CLIENT_STREAMING, BIDI_STREAMING -> Validate.isTrue(
                    hasResponseObserver(method, 1),
                    "Expected StreamObserver<Request> method(StreamObserver<Response>): %s",
                    method
            );
        }
    }

    private static boolean hasResponseObserver(Method method, int parameterCount) {
        return method.getParameterCount() == parameterCount && method.getParameterTypes()[parameterCount - 1] == StreamObserver.class;
    }

    static void validateMessages(ServiceMetadata service) {
        Validate.notEmpty(service.getMethods(), "No RPC methods on %s", service.getType());
        for (MethodMetadata method : service.getMethods()) {
            ClientMessageValidator.validateRoot(method.getRequestType(), method.getMethod());
            ClientMessageValidator.validateRoot(method.getResponseType(), method.getMethod());
        }
    }
}
