package com.gerardnantel.grpc.service;

import static com.gerardnantel.grpc.service.ServiceSchemaValidatorFixture.compatibleSchema;
import static com.gerardnantel.grpc.service.ServiceSchemaValidatorFixture.schemaWithMethod;
import static com.gerardnantel.grpc.service.ServiceSchemaValidatorFixture.schemaWithService;
import static com.gerardnantel.grpc.service.ServiceSchemaValidatorFixture.streamingSchema;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import io.grpc.BindableService;
import org.junit.Test;

/**
 * Verifies service, RPC, streaming, and message compatibility diagnostics.
 */
public class ServiceSchemaValidatorTest {
    @Test
    public void rejectsNullSchema() {
        try {
            new ProtoMapper(null);
            fail("Expected a null schema to be rejected");
        } catch (NullPointerException exception) {
            assertEquals("schema", exception.getMessage());
        }
    }

    @Test
    public void acceptsCompatibleService() throws Exception {
        assertCompatibleService(new ServiceSchemaValidatorFixture.CompatibleService(), streamingSchema(false, false));
    }

    @Test
    public void acceptsCompatibleClientStreamingService() throws Exception {
        assertCompatibleService(new ServiceSchemaValidatorFixture.ClientStreamingService(), streamingSchema(true, false));
    }

    @Test
    public void acceptsCompatibleServerStreamingService() throws Exception {
        assertCompatibleService(new ServiceSchemaValidatorFixture.ServerStreamingService(), streamingSchema(false, true));
    }

    @Test
    public void acceptsCompatibleBidiStreamingService() throws Exception {
        assertCompatibleService(new ServiceSchemaValidatorFixture.BidiStreamingService(), streamingSchema(true, true));
    }

    @Test
    public void reportsWrongServiceName() throws Exception {
        assertMismatch(
                new ServiceSchemaValidatorFixture.WrongService(),
                schemaWithService("Other"),
                ServiceSchemaValidatorFixture.WrongService.class.getName(),
                "declares protobuf service example.Missing",
                "schema contains no such service descriptor"
        );
    }

    @Test
    public void reportsMissingAndExtraMethods() throws Exception {
        assertMismatch(
                new ServiceSchemaValidatorFixture.MissingMethodService(),
                schemaWithMethod("Call"),
                "method missing declares protobuf RPC example.Echo/Missing",
                "descriptor example.Echo contains no such method",
                "has no Java method mapped to protobuf descriptor example.Echo.Call"
        );
    }

    @Test
    public void reportsDuplicateJavaMethodNames() throws Exception {
        assertMismatch(
                new ServiceSchemaValidatorFixture.DuplicateMethodService(),
                compatibleSchema(),
                "maps Java methods",
                "'first'",
                "'second'",
                "duplicate protobuf RPC example.Echo.Call"
        );
    }

    @Test
    public void reportsStreamingShapeMismatch() throws Exception {
        assertMismatch(
                new ServiceSchemaValidatorFixture.ClientStreamingService(),
                streamingSchema(false, false),
                "method call mapped to protobuf descriptor example.Echo.Call",
                "declares CLIENT_STREAMING",
                "clientStreaming=false",
                "serverStreaming=false"
        );
    }

    @Test
    public void reportsUnaryServerStreamingMismatch() throws Exception {
        assertMismatch(
                new ServiceSchemaValidatorFixture.CompatibleService(),
                streamingSchema(false, true),
                "declares UNARY",
                "clientStreaming=false",
                "serverStreaming=true"
        );
    }

    @Test
    public void reportsServerStreamingClientStreamingMismatch() throws Exception {
        assertMismatch(
                new ServiceSchemaValidatorFixture.ServerStreamingService(),
                streamingSchema(true, true),
                "declares SERVER_STREAMING",
                "clientStreaming=true",
                "serverStreaming=true"
        );
    }

    @Test
    public void reportsBidiServerStreamingMismatch() throws Exception {
        assertMismatch(
                new ServiceSchemaValidatorFixture.BidiStreamingService(),
                streamingSchema(true, false),
                "declares BIDI_STREAMING",
                "clientStreaming=true",
                "serverStreaming=false"
        );
    }

    @Test
    public void reportsRequestAndResponseMismatches() throws Exception {
        assertMismatch(
                new ServiceSchemaValidatorFixture.WrongMessagesService(),
                compatibleSchema(),
                "incompatible request mapping to protobuf descriptor example.Request",
                "has protobuf name example.OtherRequest but protobuf descriptor is example.Request",
                "incompatible response mapping to protobuf descriptor example.Response",
                "has protobuf name example.OtherResponse but protobuf descriptor is example.Response"
        );
    }

    @Test
    @SuppressWarnings("unchecked")
    public void failedValidationDoesNotMutateMapperRegistries() throws Exception {
        ProtoMapper mapper = new ProtoMapper(compatibleSchema());
        assertMismatch(mapper, new ServiceSchemaValidatorFixture.MissingMethodService(), "contains no such method");

        BindableService service = mapper.createBindableService(new ServiceSchemaValidatorFixture.CompatibleService());
        io.grpc.MethodDescriptor<ServiceSchemaValidatorFixture.CompatibleRequest, ?> method = (io.grpc.MethodDescriptor<ServiceSchemaValidatorFixture.CompatibleRequest, ?>) service
                .bindService()
                .getMethods()
                .iterator()
                .next()
                .getMethodDescriptor();

        method.getRequestMarshaller().stream(new ServiceSchemaValidatorFixture.CompatibleRequest());
    }

    private static void assertMismatch(Object service, ProtoSchema schema, String... expectedFragments) {
        assertMismatch(new ProtoMapper(schema), service, expectedFragments);
    }

    private static void assertCompatibleService(Object serviceImplementation, ProtoSchema schema) {
        BindableService service = new ProtoMapper(schema).createBindableService(serviceImplementation);

        assertEquals("example.Echo", service.bindService().getServiceDescriptor().getName());
    }

    private static void assertMismatch(ProtoMapper mapper, Object service, String... expectedFragments) {
        try {
            mapper.createBindableService(service);
            fail("Expected service schema validation to fail");
        } catch (IllegalArgumentException exception) {
            for (String expectedFragment : expectedFragments) {
                assertTrue(exception.getMessage(), exception.getMessage().contains(expectedFragment));
            }
        }
    }
}
