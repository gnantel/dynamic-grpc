package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.field.writer.FieldWriterFactory;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.google.protobuf.Descriptors.Descriptor;

/**
 * Validates discovered Java message metadata against protobuf message descriptors.
 *
 * <p>
 * Validation safely traverses recursive message graphs, and all discovered mismatches are reported together.
 */
public final class MessageSchemaValidator {
    private static final String TYPE_URL_SEPARATOR = "/";

    private final MessageValidatorFactory validatorFactory;

    public MessageSchemaValidator(
            MessageMetadataRegistry metadataRegistry,
            ProtoSchema schema,
            FieldWriterFactory fieldWriterFactory
    ) {
        validatorFactory = new MessageValidatorFactory(metadataRegistry, schema, fieldWriterFactory);
    }

    public void validate(MessageMetadata javaMessage, Descriptor protobufMessage) {
        MessageValidation validation = new MessageValidation();
        validatorFactory.create(javaMessage, protobufMessage, validation).validateRoot();
        validation.throwIfInvalid();
    }

    static String protobufNameFromTypeUrl(String typeUrl) {
        int separatorIndex = typeUrl.lastIndexOf(TYPE_URL_SEPARATOR);
        return separatorIndex < 0 ? typeUrl : typeUrl.substring(separatorIndex + 1);
    }
}
