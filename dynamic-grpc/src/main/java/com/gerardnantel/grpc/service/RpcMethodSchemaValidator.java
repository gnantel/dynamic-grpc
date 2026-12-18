package com.gerardnantel.grpc.service;

import com.gerardnantel.grpc.message.MessageMetadata;
import com.gerardnantel.grpc.message.MessageMetadataRegistry;
import com.gerardnantel.grpc.message.MessageSchemaValidator;
import com.google.protobuf.Descriptors.Descriptor;
import com.google.protobuf.Descriptors.MethodDescriptor;
import java.lang.reflect.Type;

/**
 * Validates one discovered Java RPC against one protobuf method descriptor.
 */
final class RpcMethodSchemaValidator {
    private final MethodMetadata javaMethod;
    private final MethodDescriptor protobufMethod;
    private final MessageMetadataRegistry messageMetadataRegistry;
    private final MessageSchemaValidator messageSchemaValidator;
    private final ServiceValidation validation;

    RpcMethodSchemaValidator(
            MethodMetadata javaMethod,
            MethodDescriptor protobufMethod,
            MessageMetadataRegistry messageMetadataRegistry,
            MessageSchemaValidator messageSchemaValidator,
            ServiceValidation validation
    ) {
        this.javaMethod = javaMethod;
        this.protobufMethod = protobufMethod;
        this.messageMetadataRegistry = messageMetadataRegistry;
        this.messageSchemaValidator = messageSchemaValidator;
        this.validation = validation;
    }

    void validate() {
        validateStreamingShape();
        validateMessage("request", javaMethod.getRequestType(), protobufMethod.getInputType());
        validateMessage("response", javaMethod.getResponseType(), protobufMethod.getOutputType());
    }

    private void validateStreamingShape() {
        if (hasCompatibleStreamingShape()) {
            return;
        }
        validation.addMismatch(
                validation.javaMethodLocation(javaMethod, protobufMethod) + " declares " + javaMethod.getCallType()
                        + " but the descriptor has clientStreaming=" + protobufMethod.isClientStreaming()
                        + " and serverStreaming=" + protobufMethod.isServerStreaming()
        );
    }

    private boolean hasCompatibleStreamingShape() {
        io.grpc.MethodDescriptor.MethodType callType = javaMethod.getGrpcCallType();
        boolean clientStreaming = !callType.clientSendsOneMessage();
        boolean serverStreaming = !callType.serverSendsOneMessage();
        return protobufMethod.isClientStreaming() == clientStreaming
                && protobufMethod.isServerStreaming() == serverStreaming;
    }

    private void validateMessage(String direction, Type javaMessageType, Descriptor protobufMessage) {
        MessageMetadata javaMessage = messageMetadataRegistry.getForType(javaMessageType);
        if (hasJavaMessageMetadata(javaMessage)) {
            validateDiscoveredMessage(direction, javaMessage, protobufMessage);
        } else {
            validation.addMismatch(
                    validation.javaMethodLocation(javaMethod, protobufMethod) + " has no discovered Java " + direction
                            + " metadata for " + javaMessageType.getTypeName()
            );
        }
    }

    private static boolean hasJavaMessageMetadata(MessageMetadata javaMessage) {
        return javaMessage != null;
    }

    private void validateDiscoveredMessage(
            String direction,
            MessageMetadata javaMessage,
            Descriptor protobufMessage
    ) {
        try {
            messageSchemaValidator.validate(javaMessage, protobufMessage);
        } catch (IllegalArgumentException exception) {
            validation.addMismatch(
                    validation.javaMethodLocation(javaMethod, protobufMethod) + " has incompatible " + direction
                            + " mapping to protobuf descriptor " + protobufMessage.getFullName() + ":\n   "
                            + exception.getMessage().replace("\n", "\n   ")
            );
        }
    }
}
