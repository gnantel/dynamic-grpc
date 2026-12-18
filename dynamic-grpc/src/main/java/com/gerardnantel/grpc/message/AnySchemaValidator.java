package com.gerardnantel.grpc.message;

import static com.gerardnantel.grpc.message.MessageSchemaValidator.protobufNameFromTypeUrl;
import static com.gerardnantel.grpc.message.MessageValidationDiagnostics.formatJavaFieldLocation;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.ProtoBufType;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.google.protobuf.Descriptors.Descriptor;
import com.google.protobuf.Descriptors.FieldDescriptor;
import java.util.Collection;
import java.util.Map;

/**
 * Validates Java protobuf {@code Any} alternatives and resolves their payload descriptors.
 *
 * <p>
 * A supported alternative is an {@code @Any}-annotated, singular mapped message payload whose declared type is not a collection or map. Its
 * protobuf field uses the {@code google.protobuf.Any} envelope, its payload URL is present in the schema, and alternatives sharing an
 * envelope field number use distinct payload URLs.
 */
final class AnySchemaValidator {
    private static final String PROTOBUF_ANY = com.google.protobuf.Any.getDescriptor().getFullName();

    private final ProtoSchema schema;
    private final MessageMetadata javaMessage;
    private final FieldMetadata javaField;
    private final FieldDescriptor protobufField;
    private final MessageValidation validation;

    AnySchemaValidator(
            ProtoSchema schema,
            MessageMetadata javaMessage,
            FieldMetadata javaField,
            FieldDescriptor protobufField,
            MessageValidation validation
    ) {
        this.schema = schema;
        this.javaMessage = javaMessage;
        this.javaField = javaField;
        this.protobufField = protobufField;
        this.validation = validation;
    }

    Descriptor validate() {
        if (isSupportedAlternative(javaMessage, javaField)) {
            return validateSupportedAlternative();
        }
        reportUnsupportedTarget();
        return null;
    }

    static boolean isSupportedAlternative(MessageMetadata javaMessage, FieldMetadata javaField) {
        Class<?> declaredType = javaMessage.resolveDeclaredFieldType(javaField).getRawType();
        return javaField.isAny()
                && javaField.getProtoBufType() == ProtoBufType.Message
                && !Collection.class.isAssignableFrom(declaredType)
                && !Map.class.isAssignableFrom(declaredType);
    }

    private Descriptor validateSupportedAlternative() {
        if (protobufField.getType() != FieldDescriptor.Type.MESSAGE) {
            return null;
        }
        if (isUnsupportedEnvelope()) {
            reportEnvelopeMismatch();
            return null;
        }
        return findPayloadDescriptor();
    }

    private void reportUnsupportedTarget() {
        validation.report(
                formatJavaFieldLocation(javaMessage, javaField) + " annotated with @Any has Java type "
                        + javaMessage.resolveDeclaredFieldType(javaField).getType().getTypeName()
                        + "; @Any requires a singular mapped message payload"
        );
    }

    private boolean isUnsupportedEnvelope() {
        return !PROTOBUF_ANY.equals(protobufField.getMessageType().getFullName());
    }

    private void reportEnvelopeMismatch() {
        validation.report(
                formatJavaFieldLocation(javaMessage, javaField) + " annotated with @Any maps to protobuf descriptor "
                        + protobufField.getFullName() + " whose message type is " + protobufField.getMessageType().getFullName()
                        + "; expected " + PROTOBUF_ANY
        );
    }

    private Descriptor findPayloadDescriptor() {
        try {
            return schema.getMessageDescriptor(protobufNameFromTypeUrl(javaField.getTypeUrl()));
        } catch (IllegalArgumentException exception) {
            validation.report(
                    formatJavaFieldLocation(javaMessage, javaField) + " annotated with @Any targets " + javaField.getTypeUrl()
                            + " through protobuf descriptor " + protobufField.getFullName()
                            + " but that payload is absent from the protobuf schema"
            );
            return null;
        }
    }
}
