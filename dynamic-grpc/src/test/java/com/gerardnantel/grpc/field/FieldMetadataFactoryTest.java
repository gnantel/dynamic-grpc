package com.gerardnantel.grpc.field;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.UInt32;
import com.gerardnantel.grpc.message.MessageMetadata;
import java.lang.reflect.AnnotatedTypeVariable;
import java.lang.reflect.Field;
import org.junit.Test;

/**
 * Verifies field metadata resolution for reflected array shapes.
 */
public class FieldMetadataFactoryTest {
    @Test
    public void resolvesArrayErasureWithoutAnnotatedArrayType() {
        Field field = arrayErasureField();
        MessageMetadata parentMessage = mock(MessageMetadata.class);
        when(parentMessage.getType()).thenReturn(TestMessage.class);
        ProtoField protoField = mock(ProtoField.class);
        when(protoField.value()).thenReturn(1);

        FieldMetadata metadata = new FieldMetadataFactory().create(field, protoField, parentMessage);

        assertTrue(metadata.isRepeatedArray());
        assertEquals(Integer.class, metadata.getEffectiveRawType());
        assertEquals(ProtoBufType.UInt32, metadata.getProtoBufType());
    }

    private static Field arrayErasureField() {
        Field field = mock(Field.class);
        doReturn(Integer[].class).when(field).getType();
        when(field.getGenericType()).thenReturn(Integer[].class);
        when(field.getAnnotatedType()).thenReturn(mock(AnnotatedTypeVariable.class));
        when(field.getAnnotation(UInt32.class)).thenReturn(mock(UInt32.class));
        return field;
    }

    private static final class TestMessage {
    }
}
