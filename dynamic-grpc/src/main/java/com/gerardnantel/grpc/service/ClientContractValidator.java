package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.MethodType;
import com.gerardnantel.grpc.message.ClientMessageValidator;
import io.grpc.stub.StreamObserver;
import java.lang.reflect.Method;
import org.apache.commons.lang3.Validate;

/** Rejects methods that cannot be dispatched as unary observer calls before message discovery can change the mapper's registries. */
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
        Validate.isTrue(rpc.type() == MethodType.UNARY, "Only unary client calls are supported: %s", method);
        Validate.isTrue(hasObserverSignature(method), "Expected void method(Request, StreamObserver<Response>): %s", method);
    }

    private static boolean hasObserverSignature(Method method) {
        return method.getParameterCount() == 2 && method.getParameterTypes()[1] == StreamObserver.class;
    }

    static void validateMessages(ServiceMetadata service) {
        Validate.notEmpty(service.getMethods(), "No RPC methods on %s", service.getType());
        for (MethodMetadata method : service.getMethods()) {
            ClientMessageValidator.validateRoot(method.getRequestType(), method.getMethod());
            ClientMessageValidator.validateRoot(method.getResponseType(), method.getMethod());
        }
    }
}
