package com.gerardnantel.grpc.test;

import com.gerardnantel.grpc.Any;
import com.gerardnantel.grpc.Fixed32;
import com.gerardnantel.grpc.Fixed64;
import com.gerardnantel.grpc.OneOf;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.gerardnantel.grpc.SFixed32;
import com.gerardnantel.grpc.SFixed64;
import com.gerardnantel.grpc.SInt32;
import com.gerardnantel.grpc.SInt64;
import com.gerardnantel.grpc.UInt32;
import com.gerardnantel.grpc.UInt64;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Exercises every supported annotated message field through reflective mapping.
 */
@ProtoMessage(url = "com.gerardnantel.TestMessage")
@SuppressWarnings("UnusedVariable")
public class TestMessage {
    @ProtoField(1)
    private int int32Field;

    @ProtoField(2)
    @UInt32
    private int unsignedInt32Field;

    @ProtoField(3)
    @SInt32
    private int signedInt32Field;

    @ProtoField(4)
    private long int64Field;

    @ProtoField(5)
    @UInt64
    private long unsignedInt64Field;

    @ProtoField(6)
    @SInt64
    private long signedInt64Field;

    @ProtoField(7)
    private boolean boolField;

    @ProtoField(8)
    private TestEnum enumField;

    @ProtoField(9)
    @Fixed64
    private long fixed64Field;

    @ProtoField(10)
    @SFixed64
    private long signedFixed64Field;

    @ProtoField(11)
    private double doubleField;

    @ProtoField(12)
    private String stringField;

    @ProtoField(13)
    private byte[] bytesField;

    @ProtoField(14)
    @Fixed32
    private int fixed32Field;

    @ProtoField(15)
    @SFixed32
    private int signedFixed32Field;

    @ProtoField(16)
    private float floatField;

    @ProtoField(17)
    private TestMessage messageField;

    @ProtoField(18)
    @Any
    private FooV1 fooV1Field;

    @ProtoField(18)
    @Any
    private FooV2 fooV2Field;

    @ProtoField(21)
    private List<Integer> int32List;

    @ProtoField(22)
    private List<@UInt32 Integer> unsignedInt32List;

    @ProtoField(23)
    private List<@SInt32 Integer> signedInt32List;

    @ProtoField(24)
    private List<Long> int64List;

    @ProtoField(25)
    private List<@UInt64 Long> unsignedInt64List;

    @ProtoField(26)
    private List<@SInt64 Long> signedInt64List;

    @ProtoField(27)
    private List<Boolean> boolList;

    @ProtoField(28)
    private List<TestEnum> enumList;

    @ProtoField(29)
    private List<@Fixed64 Long> fixed64List;

    @ProtoField(30)
    private List<@SFixed64 Long> signedFixed64List;

    @ProtoField(31)
    private List<Double> doubleList;

    @ProtoField(32)
    private List<String> stringList;

    @ProtoField(33)
    private List<byte[]> bytesList;

    @ProtoField(34)
    private List<@Fixed32 Integer> fixed32List;

    @ProtoField(35)
    private List<@SFixed32 Integer> signedFixed32List;

    @ProtoField(36)
    private List<Float> floatList;

    @ProtoField(37)
    private List<TestMessage> messageList;

    @ProtoField(101)
    private int[] int32Array;

    @ProtoField(102)
    private String[] stringArray;

    @ProtoField(103)
    private TestMessage[] messageArray;

    @ProtoField(104)
    private byte[][] bytesArray;

    @ProtoField(105)
    private Set<Integer> int32Set;

    @ProtoField(106)
    private Set<String> stringSet;

    @ProtoField(41)
    private Map<Integer, Integer> int32ByInt32;

    @ProtoField(42)
    private Map<@UInt32 Integer, Integer> int32ByUnsignedInt32;

    @ProtoField(43)
    private Map<@SInt32 Integer, Integer> int32BySignedInt32;

    @ProtoField(44)
    private Map<Long, Integer> int32ByInt64;

    @ProtoField(45)
    private Map<@UInt64 Long, Integer> int32ByUnsignedInt64;

    @ProtoField(46)
    private Map<@SInt64 Long, Integer> int32BySignedInt64;

    @ProtoField(47)
    private Map<Boolean, Integer> int32ByBool;

    @ProtoField(49)
    private Map<@Fixed64 Long, Integer> int32ByFixed64;

    @ProtoField(50)
    private Map<@SFixed64 Long, Integer> int32BySignedFixed64;

    @ProtoField(52)
    private Map<String, Integer> int32ByString;

    @ProtoField(54)
    private Map<@Fixed32 Integer, Integer> int32ByFixed32;

    @ProtoField(55)
    private Map<@SFixed32 Integer, Integer> int32BySignedFixed32;

    @ProtoField(62)
    private Map<Integer, @UInt32 Integer> unsignedInt32ByInt32;

    @ProtoField(63)
    private Map<Integer, @SInt32 Integer> signedInt32ByInt32;

    @ProtoField(64)
    private Map<Integer, Long> int64ByInt32;

    @ProtoField(65)
    private Map<Integer, @UInt64 Long> unsignedInt64ByInt32;

    @ProtoField(66)
    private Map<Integer, @SInt64 Long> signedInt64ByInt32;

    @ProtoField(67)
    private Map<Integer, Boolean> boolsByInt32;

    @ProtoField(68)
    private Map<Integer, TestEnum> enumsByInt32;

    @ProtoField(69)
    private Map<Integer, @Fixed64 Long> fixed64ByInt32;

    @ProtoField(70)
    private Map<Integer, @SFixed64 Long> signedFixed64ByInt32;

    @ProtoField(71)
    private Map<Integer, Double> doublesByInt32;

    @ProtoField(72)
    private Map<Integer, String> stringsByInt32;

    @ProtoField(73)
    private Map<Integer, byte[]> bytesByInt32;

    @ProtoField(74)
    private Map<Integer, @Fixed32 Integer> fixed32ByInt32;

    @ProtoField(75)
    private Map<Integer, @SFixed32 Integer> signedFixed32ByInt32;

    @ProtoField(76)
    private Map<Integer, Float> floatsByInt32;

    @ProtoField(77)
    private Map<Integer, TestMessage> messagesByInt32;

    @ProtoField(80)
    @OneOf(name = "optional_int")
    private Integer optionalInt32Field;

    @ProtoField(81)
    @OneOf(name = "all_fields_union")
    private Integer int32OneOf;

    @ProtoField(82)
    @OneOf(name = "all_fields_union")
    @UInt32
    private Integer unsignedInt32OneOf;

    @ProtoField(83)
    @OneOf(name = "all_fields_union")
    @SInt32
    private Integer signedInt32OneOf;

    @ProtoField(84)
    @OneOf(name = "all_fields_union")
    private Long int64OneOf;

    @ProtoField(85)
    @OneOf(name = "all_fields_union")
    @UInt64
    private Long unsignedInt64OneOf;

    @ProtoField(86)
    @OneOf(name = "all_fields_union")
    @SInt64
    private Long signedInt64OneOf;

    @ProtoField(87)
    @OneOf(name = "all_fields_union")
    private Boolean boolOneOf;

    @ProtoField(88)
    @OneOf(name = "all_fields_union")
    private TestEnum enumOneOf;

    @ProtoField(89)
    @OneOf(name = "all_fields_union")
    @Fixed64
    private Long fixed64OneOf;

    @ProtoField(90)
    @OneOf(name = "all_fields_union")
    @SFixed64
    private Long signedFixed64OneOf;

    @ProtoField(91)
    @OneOf(name = "all_fields_union")
    private Double doubleOneOf;

    @ProtoField(92)
    @OneOf(name = "all_fields_union")
    private String stringOneOf;

    @ProtoField(93)
    @OneOf(name = "all_fields_union")
    private byte[] bytesOneOf;

    @ProtoField(94)
    @OneOf(name = "all_fields_union")
    @Fixed32
    private Integer fixed32OneOf;

    @ProtoField(95)
    @OneOf(name = "all_fields_union")
    @SFixed32
    private Integer signedFixed32OneOf;

    @ProtoField(96)
    @OneOf(name = "all_fields_union")
    private Float floatOneOf;

    @ProtoField(97)
    @OneOf(name = "all_fields_union")
    private TestMessage messageOneOf;

    @ProtoField(98)
    @Any
    private FooV1 fooV1OneOf;

    @ProtoField(98)
    @Any
    private FooV2 fooV2OneOf;
}
