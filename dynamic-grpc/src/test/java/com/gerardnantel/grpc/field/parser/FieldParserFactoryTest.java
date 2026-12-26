package com.gerardnantel.grpc.field.parser;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.field.ProtoBufType;
import com.gerardnantel.grpc.field.reader.FieldReaderFactory;
import com.gerardnantel.grpc.field.reader.IFieldReader;
import com.gerardnantel.grpc.field.setter.FieldSetterFactory;
import com.gerardnantel.grpc.field.setter.IFieldSetter;
import com.google.common.reflect.TypeToken;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
import org.junit.Test;

/**
 * Verifies parser selection for packed and unpacked Java field shapes.
 */
public class FieldParserFactoryTest {
    private final FieldReaderFactory fieldReaderFactory = mock(FieldReaderFactory.class);
    private final FieldSetterFactory fieldSetterFactory = mock(FieldSetterFactory.class);
    private final IFieldReader<?> fieldReader = mock(IFieldReader.class);
    private final IFieldSetter<?> fieldSetter = mock(IFieldSetter.class);
    private final FieldParserFactory factory = new FieldParserFactory(fieldReaderFactory, fieldSetterFactory);

    @Test
    public void selectsPackedParserForNumericList() throws Exception {
        assertTrue(parserFor("integerList", Integer.class) instanceof PackedRepeatedFieldParser);
    }

    @Test
    public void selectsPackedParserForBooleanList() throws Exception {
        assertTrue(parserFor("booleanList", Boolean.class) instanceof PackedRepeatedFieldParser);
    }

    @Test
    public void selectsPackedParserForEnumList() throws Exception {
        assertTrue(parserFor("enumList", TestEnum.class) instanceof PackedRepeatedFieldParser);
    }

    @Test
    public void selectsPackedParserForPrimitiveArray() throws Exception {
        assertTrue(parserFor("integerArray", int.class) instanceof PackedRepeatedFieldParser);
    }

    @Test
    public void rejectsNonPackableList() throws Exception {
        assertFalse(parserFor("stringList", String.class) instanceof PackedRepeatedFieldParser);
    }

    @Test
    public void selectsPackedParserForNumericSet() throws Exception {
        assertTrue(parserFor("integerSet", Integer.class) instanceof PackedRepeatedFieldParser);
    }

    @SuppressWarnings("unchecked")
    private IFieldParser parserFor(String fieldName, Class<?> effectiveRawType) throws Exception {
        FieldMetadata metadata = metadataFor(fieldName, effectiveRawType);
        when(fieldReaderFactory.create(metadata)).thenReturn((IFieldReader) fieldReader);
        var resolvedFieldType = TypeToken.of(metadata.getField().getGenericType());
        when(fieldSetterFactory.create(metadata.getField(), resolvedFieldType)).thenReturn((IFieldSetter) fieldSetter);
        return factory.create(metadata, resolvedFieldType);
    }

    private FieldMetadata metadataFor(String fieldName, Class<?> effectiveRawType) throws Exception {
        Field field = TestFields.class.getDeclaredField(fieldName);
        ProtoBufType protoBufType = effectiveRawType == String.class ? ProtoBufType.String : ProtoBufType.Int32;
        return new FieldMetadata(field, effectiveRawType, effectiveRawType, protoBufType, 1, null, null);
    }

    private enum TestEnum {
        VALUE
    }

    @SuppressWarnings("UnusedVariable")
    private static class TestFields {
        private List<Integer> integerList;
        private List<Boolean> booleanList;
        private List<TestEnum> enumList;
        private int[] integerArray;
        private List<String> stringList;
        private Set<Integer> integerSet;
    }
}
