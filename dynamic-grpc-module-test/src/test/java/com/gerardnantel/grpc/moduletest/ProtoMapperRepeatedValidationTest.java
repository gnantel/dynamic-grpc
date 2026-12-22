package com.gerardnantel.grpc.moduletest;

import static com.gerardnantel.grpc.moduletest.ProtoMapperRepeatedValidationFixture.ArraySetElementService;
import static com.gerardnantel.grpc.moduletest.ProtoMapperRepeatedValidationFixture.ByteArraySetService;
import static com.gerardnantel.grpc.moduletest.ProtoMapperRepeatedValidationFixture.CompatibleSetService;
import static com.gerardnantel.grpc.moduletest.ProtoMapperRepeatedValidationFixture.CompatibleGenericResolvedSetService;
import static com.gerardnantel.grpc.moduletest.ProtoMapperRepeatedValidationFixture.CustomSetDeclarationService;
import static com.gerardnantel.grpc.moduletest.ProtoMapperRepeatedValidationFixture.GenericSingularSetService;
import static com.gerardnantel.grpc.moduletest.ProtoMapperRepeatedValidationFixture.IncompatibleGenericResolvedSetService;
import static com.gerardnantel.grpc.moduletest.ProtoMapperRepeatedValidationFixture.IncompatibleSetDeclarationService;
import static com.gerardnantel.grpc.moduletest.ProtoMapperRepeatedValidationFixture.MapSetElementService;
import static com.gerardnantel.grpc.moduletest.ProtoMapperRepeatedValidationFixture.NestedSetElementService;
import static com.gerardnantel.grpc.moduletest.ProtoMapperRepeatedValidationFixture.RawSetDeclarationService;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.gerardnantel.grpc.mapper.ProtoMapper;
import org.junit.Test;

/**
 * Verifies schema-free repeated mapping failures remain actionable and transactional.
 */
public class ProtoMapperRepeatedValidationTest {
    @Test
    public void rejectsIncompatibleSetDeclarationsWithoutSchema() {
        assertNoSchemaConstructionFails(
                new IncompatibleSetDeclarationService(),
                "cannot accept parser-created java.util.LinkedHashSet",
                "declare a compatible java.util.Set type"
        );
    }

    private static void assertNoSchemaConstructionFails(Object service, String... expectedMessages) {
        assertNoSchemaConstructionFails(new ProtoMapper(), service, expectedMessages);
    }

    private static void assertNoSchemaConstructionFails(
            ProtoMapper mapper,
            Object service,
            String... expectedMessages
    ) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> mapper.createBindableService(service)
        );
        for (String expectedMessage : expectedMessages) {
            assertTrue(exception.getMessage(), exception.getMessage().contains(expectedMessage));
        }
    }

    @Test
    public void rejectsByteArraySetsWithoutSchema() {
        assertNoSchemaConstructionFails(
                new ByteArraySetService(),
                "Set<byte[]> cannot collapse equal protobuf bytes values",
                "use java.util.List<byte[]> or byte[][]"
        );
    }

    @Test
    public void rejectsCustomSetDeclarationsWithoutClassCastFailure() {
        assertNoSchemaConstructionFails(
                new CustomSetDeclarationService(),
                "cannot accept parser-created java.util.LinkedHashSet",
                "declare a compatible java.util.Set type"
        );
    }

    @Test
    public void rejectsRawSetDeclarationsActionably() {
        assertNoSchemaConstructionFails(
                new ProtoMapper(),
                new RawSetDeclarationService(),
                "element type cannot be determined",
                "declare a parameterized java.util.Set<T> type"
        );
    }

    @Test
    public void failedConstructionLeavesMapperRegistriesClean() {
        ProtoMapper mapper = new ProtoMapper();

        assertNoSchemaConstructionFails(
                mapper,
                new IncompatibleSetDeclarationService(),
                "cannot accept parser-created java.util.LinkedHashSet"
        );

        assertTrue(mapper.createBindableService(new CompatibleSetService()) != null);
        assertNoSchemaConstructionFails(
                mapper,
                new IncompatibleSetDeclarationService(),
                "cannot accept parser-created java.util.LinkedHashSet"
        );
    }

    @Test
    public void rejectsIncompatibleResolvedGenericSetAndKeepsMapperClean() {
        ProtoMapper mapper = new ProtoMapper();

        assertNoSchemaConstructionFails(
                mapper,
                new IncompatibleGenericResolvedSetService(),
                "declares repeated Java type java.util.SortedSet<java.lang.Integer>",
                "cannot accept parser-created java.util.LinkedHashSet"
        );

        assertTrue(mapper.createBindableService(new CompatibleGenericResolvedSetService()) != null);
        assertNoSchemaConstructionFails(
                mapper,
                new IncompatibleGenericResolvedSetService(),
                "cannot accept parser-created java.util.LinkedHashSet"
        );
    }

    @Test
    public void rejectsResolvedGenericSingularSetAndKeepsMapperClean() {
        ProtoMapper mapper = new ProtoMapper();

        assertNoSchemaConstructionFails(
                mapper,
                new GenericSingularSetService(),
                "resolves to Java collection type java.util.Set<java.lang.Integer>",
                "field metadata is singular"
        );

        assertTrue(mapper.createBindableService(new CompatibleSetService()) != null);
        assertNoSchemaConstructionFails(
                mapper,
                new GenericSingularSetService(),
                "repeated fields require a declared java.util.List or java.util.Set"
        );
    }

    @Test
    public void rejectsNestedRepeatedElementsAndKeepsMapperClean() {
        ProtoMapper mapper = new ProtoMapper();

        assertNestedElementFailure(mapper, new NestedSetElementService(), "java.util.Set<java.lang.String>");
        assertTrue(mapper.createBindableService(new CompatibleSetService()) != null);
        assertNestedElementFailure(mapper, new MapSetElementService(), "java.util.Map<java.lang.String, java.lang.String>");
        assertTrue(mapper.createBindableService(new CompatibleSetService()) != null);
        assertNestedElementFailure(mapper, new ArraySetElementService(), "java.lang.String[]");
        assertTrue(mapper.createBindableService(new CompatibleSetService()) != null);
    }

    private static void assertNestedElementFailure(ProtoMapper mapper, Object service, String elementType) {
        assertNoSchemaConstructionFails(
                mapper,
                service,
                "has unsupported repeated element type " + elementType,
                "repeated field elements cannot be collection-valued or nested arrays"
        );
    }

}
