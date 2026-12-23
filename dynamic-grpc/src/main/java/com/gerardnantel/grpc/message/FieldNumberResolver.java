package com.gerardnantel.grpc.message;

import com.google.common.base.Ascii;
import com.google.common.base.CaseFormat;
import com.google.common.collect.ImmutableListMultimap;
import com.google.common.collect.Multimaps;
import com.google.protobuf.Descriptors.Descriptor;
import com.google.protobuf.Descriptors.FieldDescriptor;
import java.lang.reflect.Field;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Matches Java names to one message's protobuf numbers. Keeping every descriptor for a spelling prevents an exact match from silently
 * hiding a second, conventionally equivalent name.
 */
final class FieldNumberResolver {
    private static final Pattern SNAKE_CASE = Pattern.compile("[a-z][a-z0-9]*(_[a-z0-9]+)+");
    private static final Pattern LETTER_AFTER_DIGIT = Pattern.compile("(?<=[0-9])[a-z]");

    private final Descriptor message;
    private final ImmutableListMultimap<String, FieldDescriptor> fieldsByName;

    FieldNumberResolver(Descriptor message) {
        this.message = message;
        fieldsByName = Multimaps.index(message.getFields(), field -> conventionalName(field.getName()));
    }

    private static String conventionalName(String name) {
        String camelCase = SNAKE_CASE.matcher(name).matches() ? CaseFormat.LOWER_UNDERSCORE.to(CaseFormat.LOWER_CAMEL, name) : name;
        return LETTER_AFTER_DIGIT.matcher(camelCase).replaceAll(letter -> Ascii.toUpperCase(letter.group()));
    }

    int resolve(Field field) {
        List<FieldDescriptor> matches = fieldsByName.get(conventionalName(field.getName()));
        if (matches.size() == 1) {
            return matches.get(0).getNumber();
        }
        String location = "Java field " + field.getDeclaringClass().getName() + "." + field.getName();
        if (matches.isEmpty()) {
            throw new IllegalArgumentException(
                    location + " has no matching field in " + message.getFullName()
                            + "; specify @ProtoField or mark Java-only state transient"
            );
        }
        throw new IllegalArgumentException(
                location + " is ambiguous in " + message.getFullName()
                        + ": " + matches.stream().map(FieldDescriptor::getName).toList() + "; specify @ProtoField"
        );
    }
}
