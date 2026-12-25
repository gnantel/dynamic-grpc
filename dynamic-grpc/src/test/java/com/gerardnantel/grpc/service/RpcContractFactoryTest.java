package com.gerardnantel.grpc.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.gerardnantel.grpc.field.FieldMetadataFactory;
import com.gerardnantel.grpc.message.MessageMarshaller;
import com.gerardnantel.grpc.message.MessageMarshallerFactory;
import com.gerardnantel.grpc.message.MessageMetadataRegistry;
import com.gerardnantel.grpc.message.MessageParserRegistryPopulator;
import com.gerardnantel.grpc.message.MessageWriterRegistryPopulator;
import com.gerardnantel.grpc.service.ServiceSchemaValidatorFixture.BidiStreamingService;
import com.gerardnantel.grpc.service.ServiceSchemaValidatorFixture.CompatibleRequest;
import com.gerardnantel.grpc.service.ServiceSchemaValidatorFixture.CompatibleResponse;
import io.grpc.MethodDescriptor;
import io.grpc.stub.StreamObserver;
import org.junit.Test;

/** Verifies that a service type alone supplies the wire identity and both message directions for a streaming call. */
public class RpcContractFactoryTest {
    @Test
    public void preparesBidirectionalMethodWithoutServiceInstance() throws Exception {
        MessageMarshallerFactory marshallers = mock(MessageMarshallerFactory.class);
        MessageMarshaller<CompatibleRequest> requests = mock();
        MessageMarshaller<CompatibleResponse> responses = mock();
        when(marshallers.<CompatibleRequest>create(CompatibleRequest.class)).thenReturn(requests);
        when(marshallers.<CompatibleResponse>create(CompatibleResponse.class)).thenReturn(responses);
        RpcContractFactory factory = new RpcContractFactory(
                new MessageMetadataRegistry(),
                mock(MessageParserRegistryPopulator.class),
                mock(MessageWriterRegistryPopulator.class),
                marshallers,
                new FieldMetadataFactory(),
                ServiceSchemaValidatorFixture.streamingSchema(true, true)
        );

        RpcContract contract = factory.createServerContract(ServiceMetadata.forServer(BidiStreamingService.class));

        assertEquals("example.Echo", contract.name());
        assertEquals(1, contract.methods().size());
        var method = contract.methods().entrySet().iterator().next();
        assertEquals(BidiStreamingService.class.getMethod("call", StreamObserver.class), method.getKey().getMethod());
        var descriptor = method.getValue();
        assertEquals("example.Echo/Call", descriptor.getFullMethodName());
        assertEquals(MethodDescriptor.MethodType.BIDI_STREAMING, descriptor.getType());
        assertSame(requests, descriptor.getRequestMarshaller());
        assertSame(responses, descriptor.getResponseMarshaller());
    }
}
