package com.gerardnantel.grpc.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.same;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.protobuf.Descriptors.MethodDescriptor;
import com.google.protobuf.Descriptors.ServiceDescriptor;
import java.util.List;
import java.util.Map;
import org.junit.Test;

/**
 * Verifies service validation delegates each mapped RPC to its per-method validator.
 */
public class ServiceValidatorTest {
    @Test
    public void delegatesMappedMethodValidation() {
        MethodMetadata javaMethod = mock(MethodMetadata.class);
        when(javaMethod.getRpcName()).thenReturn("Call");
        ServiceMetadata javaService = mock(ServiceMetadata.class);
        when(javaService.methodsByRpcName()).thenReturn(Map.of("Call", List.of(javaMethod)));

        MethodDescriptor protobufMethod = mock(MethodDescriptor.class);
        when(protobufMethod.getName()).thenReturn("Call");
        ServiceDescriptor protobufService = mock(ServiceDescriptor.class);
        when(protobufService.findMethodByName("Call")).thenReturn(protobufMethod);
        when(protobufService.getMethods()).thenReturn(List.of(protobufMethod));

        RpcMethodSchemaValidator methodValidator = mock(RpcMethodSchemaValidator.class);
        RpcMethodSchemaValidatorFactory methodValidatorFactory = mock(RpcMethodSchemaValidatorFactory.class);
        when(methodValidatorFactory.create(same(javaMethod), same(protobufMethod), any(ServiceValidation.class)))
                .thenReturn(methodValidator);

        new ServiceValidator(javaService, protobufService, methodValidatorFactory).validateCompleteService();

        verify(methodValidatorFactory).create(same(javaMethod), same(protobufMethod), any(ServiceValidation.class));
        verify(methodValidator).validate();
    }
}
