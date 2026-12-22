package com.gerardnantel.grpc.field;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Defines parser storage and assignment rules for supported repeated Java collection shapes.
 */
@SuppressWarnings("ImmutableEnumChecker")
public enum RepeatedCollectionStorage {
    LIST(ArrayList.class, List.class, List.class, ArrayList::new),
    SET(LinkedHashSet.class, Set.class, LinkedHashSet.class, LinkedHashSet::new);

    private final Class<?> parserCollectionType;
    private final Class<?> supportedDeclarationType;
    private final Class<?> requiredRuntimeType;
    private final Supplier<Collection<?>> collectionFactory;

    RepeatedCollectionStorage(
            Class<?> parserCollectionType,
            Class<?> supportedDeclarationType,
            Class<?> requiredRuntimeType,
            Supplier<Collection<?>> collectionFactory
    ) {
        this.parserCollectionType = parserCollectionType;
        this.supportedDeclarationType = supportedDeclarationType;
        this.requiredRuntimeType = requiredRuntimeType;
        this.collectionFactory = collectionFactory;
    }

    public static boolean isRepeatedCollection(Class<?> declaredType) {
        return List.class.isAssignableFrom(declaredType) || Set.class.isAssignableFrom(declaredType);
    }

    public static RepeatedCollectionStorage forDeclaredType(Class<?> declaredType) {
        if (List.class.isAssignableFrom(declaredType)) {
            return LIST;
        }
        if (Set.class.isAssignableFrom(declaredType)) {
            return SET;
        }
        throw new IllegalArgumentException(declaredType.getTypeName() + " is not a supported repeated collection type");
    }

    public static void validateParserStorage(FieldMetadata field) {
        validateParserStorage(field, field.getField().getGenericType(), field.getField().getType());
    }

    public static void validateParserStorage(FieldMetadata field, Type declaredType, Class<?> rawDeclaredType) {
        if (isResolvedSingularCollection(field, rawDeclaredType)) {
            throw new IllegalArgumentException(javaField(field) + " " + singularCollectionMessage(declaredType));
        }
        if (!isRepeatedCollection(rawDeclaredType)) {
            return;
        }
        RepeatedCollectionStorage storage = forDeclaredType(rawDeclaredType);
        if (!storage.isCompatibleDeclaration(rawDeclaredType)) {
            throw new IllegalArgumentException(
                    javaField(field) + " " + storage.incompatibleDeclarationMessage(declaredType)
            );
        }
        if (storage.isByteArraySet(field.getEffectiveRawType())) {
            throw new IllegalArgumentException(javaField(field) + " " + storage.byteArraySetMessage());
        }
    }

    public static boolean isResolvedSingularCollection(FieldMetadata field, Class<?> resolvedRawType) {
        return !field.isRepeated() && isRepeatedCollection(resolvedRawType);
    }

    private static String javaField(FieldMetadata field) {
        return javaField(field.getField());
    }

    static String javaField(Field field) {
        return "Java field " + field.getDeclaringClass().getName() + "." + field.getName();
    }

    public static String singularCollectionMessage(Type resolvedType) {
        return "resolves to Java collection type "
                + resolvedType.getTypeName()
                + " but field metadata is singular; repeated fields require a declared java.util.List or java.util.Set and maps require a"
                + " declared java.util.Map";
    }

    public boolean isCompatibleDeclaration(Class<?> declaredType) {
        return declaredType.isAssignableFrom(parserCollectionType);
    }

    public String incompatibleDeclarationMessage(java.lang.reflect.Type declaredType) {
        return "declares repeated Java type "
                + declaredType.getTypeName() + " which cannot accept parser-created "
                + parserCollectionType.getName() + "; declare a compatible " + supportedDeclarationType.getName() + " type";
    }

    public boolean isByteArraySet(Class<?> elementType) {
        return this == SET && elementType == byte[].class;
    }

    public String byteArraySetMessage() {
        return "has unsupported repeated Set element type byte[]; Set<byte[]> cannot collapse equal protobuf bytes values because Java"
                + " arrays use identity equality; use java.util.List<byte[]> or byte[][]";
    }

    public Class<?> supportedDeclarationType() {
        return supportedDeclarationType;
    }

    public boolean requiresNormalization(Collection<?> existingValues) {
        return !requiredRuntimeType.isInstance(existingValues);
    }

    @SuppressWarnings("unchecked")
    public <ElementType> Collection<ElementType> createParserCollection() {
        return (Collection<ElementType>) collectionFactory.get();
    }
}
