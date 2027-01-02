package com.gerardnantel.grpc.message;

import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.protobuf.Any;
import com.gerardnantel.grpc.service.ServiceMetadata;
import com.gerardnantel.grpc.utils.TypeUtils;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Arrays;
import org.apache.commons.lang3.Validate;

/**
 * Checks reachable messages even when a server previously registered them. Responses are visited first because the client must be able to
 * construct them as well as map their fields.
 */
public final class ClientMessageValidator {
    private final MessageGraph graph;
    private final MessageValidation validation = new MessageValidation();

    ClientMessageValidator(MessageMetadataRegistry registry) {
        graph = new MessageGraph(registry);
    }

    public static void validateRoot(Type type, Method method) {
        Class<?> message = TypeUtils.getRawType(type);
        Validate.isTrue(isMappedMessage(type, message), "Expected a concrete @ProtoMessage type, got %s on %s", type, method);
    }

    private static boolean isMappedMessage(Type type, Class<?> message) {
        return isResolved(type) && message.isAnnotationPresent(ProtoMessage.class) && isSupportedClass(message);
    }

    private static boolean isResolved(Type type) {
        if (type instanceof ParameterizedType parameterized) {
            return hasResolvedOwner(TypeUtils.getRawType(type), parameterized.getOwnerType())
                    && Arrays.stream(parameterized.getActualTypeArguments()).allMatch(ClientMessageValidator::isResolved);
        }
        if (type instanceof GenericArrayType array) {
            return isResolved(array.getGenericComponentType());
        }
        if (type instanceof Class<?> raw) {
            return raw.getTypeParameters().length == 0 && hasResolvedOwner(raw, raw.getDeclaringClass());
        }
        return false;
    }

    private static boolean hasResolvedOwner(Class<?> type, Type owner) {
        return owner == null || Modifier.isStatic(type.getModifiers()) || isResolved(owner);
    }

    private static boolean isSupportedClass(Class<?> type) {
        return type == Any.class || isConcrete(type);
    }

    private static boolean isConcrete(Class<?> type) {
        return !Modifier.isAbstract(type.getModifiers());
    }

    void validate(ServiceMetadata service) {
        service.getMethods().forEach(method -> graph.visit(method.getResponseType(), this::validateResponse));
        service.getMethods().forEach(method -> graph.visit(method.getRequestType(), this::validateFields));
        validation.throwIfInvalid();
    }

    private void validateResponse(MessageMetadata message) {
        Class<?> type = message.getRawType();
        Validate.isTrue(
                message.hasExplicitConstructor() || canConstruct(type),
                "Response message %s needs an accessible no-argument constructor or @ProtoConstructor",
                type.getName()
        );
        DecodedMessageValidator.validate(message);
        validateFields(message);
    }

    private static boolean canConstruct(Class<?> type) {
        if (type == Any.class || type.isRecord()) {
            return true;
        }
        if (Modifier.isAbstract(type.getModifiers())) {
            return false;
        }
        try {
            return type.getDeclaredConstructor().canAccess(null);
        } catch (NoSuchMethodException missing) {
            return false;
        }
    }

    private void validateFields(MessageMetadata message) {
        Validate.isTrue(isResolved(message.getType()), "Unresolved client message type %s", message.getType());
        message.fieldsByNumber().forEach((number, fields) -> {
            Validate.isTrue(isValidNumber(number), "Invalid protobuf field number %d on %s", number, message.getType());
            MessageFieldNumberValidator.validate(message, fields, validation);
        });
    }

    private static boolean isValidNumber(int number) {
        return number > 0 && number <= 536_870_911 && (number < 19_000 || number > 19_999);
    }
}
