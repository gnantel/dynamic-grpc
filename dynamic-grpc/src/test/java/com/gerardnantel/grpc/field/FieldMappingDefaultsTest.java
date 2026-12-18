package com.gerardnantel.grpc.field;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import java.lang.reflect.Field;
import org.junit.Test;

/**
 * Verifies the Java defaults shared by serialization and schema validation.
 */
public class FieldMappingDefaultsTest {
    @Test
    public void providesScalarDefaults() throws Exception {
        assertEquals(Double.valueOf(0.0), defaultValue("doubleValue", ProtoBufType.Double));
        assertEquals(Float.valueOf(0.0f), defaultValue("floatValue", ProtoBufType.Float));
        assertLongDefault(ProtoBufType.Int64);
        assertLongDefault(ProtoBufType.UInt64);
        assertLongDefault(ProtoBufType.Fixed64);
        assertLongDefault(ProtoBufType.SFixed64);
        assertLongDefault(ProtoBufType.SInt64);
        assertIntegerDefault(ProtoBufType.Int32);
        assertIntegerDefault(ProtoBufType.UInt32);
        assertIntegerDefault(ProtoBufType.Fixed32);
        assertIntegerDefault(ProtoBufType.SFixed32);
        assertIntegerDefault(ProtoBufType.SInt32);
        assertEquals(false, defaultValue("boolValue", ProtoBufType.Bool));
        assertEquals("", defaultValue("stringValue", ProtoBufType.String));
    }

    private static void assertLongDefault(ProtoBufType protoBufType) throws Exception {
        assertEquals(Long.valueOf(0L), defaultValue("longValue", protoBufType));
    }

    private static void assertIntegerDefault(ProtoBufType protoBufType) throws Exception {
        assertEquals(Integer.valueOf(0), defaultValue("intValue", protoBufType));
    }

    @Test
    public void providesEmptyBytesDefault() throws Exception {
        byte[] defaultValue = (byte[]) defaultValue("bytesValue", ProtoBufType.Bytes);

        assertArrayEquals(new byte[] {}, defaultValue);
    }

    @Test
    public void providesFirstEnumConstantDefault() throws Exception {
        DefaultStatus defaultValue = (DefaultStatus) defaultValue("enumValue", ProtoBufType.Enum);

        assertSame(DefaultStatus.FIRST, defaultValue);
    }

    @Test
    public void providesNullMessageDefault() throws Exception {
        assertNull(defaultValue("messageValue", ProtoBufType.Message));
    }

    private static Object defaultValue(String fieldName, ProtoBufType protoBufType) throws Exception {
        return FieldMappingDefaults.getDefaultValue(metadata(fieldName, protoBufType));
    }

    private static FieldMetadata metadata(String fieldName, ProtoBufType protoBufType) throws Exception {
        Field field = RepresentativeFieldTypes.class.getDeclaredField(fieldName);
        return new FieldMetadata(field, field.getType(), field.getGenericType(), protoBufType, 1, null, null);
    }

    @SuppressWarnings("UnusedVariable")
    private static final class RepresentativeFieldTypes {
        private double doubleValue;
        private float floatValue;
        private long longValue;
        private int intValue;
        private boolean boolValue;
        private String stringValue;
        private byte[] bytesValue;
        private DefaultStatus enumValue;
        private RepresentativeNestedMessage messageValue;
    }

    private enum DefaultStatus {
        FIRST,
        SECOND
    }

    private static final class RepresentativeNestedMessage {
    }
}
