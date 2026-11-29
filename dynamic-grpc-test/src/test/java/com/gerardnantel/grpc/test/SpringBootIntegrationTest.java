package com.gerardnantel.grpc.test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;

import com.gerardnantel.grpc.ProtoMapperAutoConfiguration;
import com.gerardnantel.grpc.field.FieldConfiguration;
import com.gerardnantel.grpc.message.MessageConfiguration;
import com.gerardnantel.grpc.service.ServiceConfiguration;
import com.gerardnantel.grpc.test.generated.TestEnum;
import com.gerardnantel.grpc.test.generated.TestGrpc;
import com.gerardnantel.grpc.test.generated.TestMessage;
import com.gerardnantel.v1.Foov1;
import com.gerardnantel.v2.Foov2;
import com.google.protobuf.Any;
import com.google.protobuf.ByteString;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.devh.boot.grpc.server.autoconfigure.GrpcServerAutoConfiguration;
import net.devh.boot.grpc.server.autoconfigure.GrpcServerFactoryAutoConfiguration;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

/** Verifies dynamic message mapping through a running Spring gRPC server. */
@RunWith(SpringRunner.class)
@SpringBootTest(
        classes = {
            GrpcServerAutoConfiguration.class,
            GrpcServerFactoryAutoConfiguration.class,
            ProtoMapperAutoConfiguration.class,
            ServiceConfiguration.class,
            MessageConfiguration.class,
            FieldConfiguration.class,
            TestConfiguration.class
        },
        webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class SpringBootIntegrationTest {
    //    @Autowired
    //    private TestService testService;

    private ManagedChannel managedChannel;
    private TestGrpc.TestBlockingStub client;

    @Before
    public void runBeforeEachTest() {
        managedChannel = ManagedChannelBuilder.forAddress("localhost", 9090)
                .usePlaintext()
                .build();

        client = TestGrpc.newBlockingStub(managedChannel);
    }

    @After
    public void runAfterEachTest() {
        managedChannel.shutdown();
    }

    //    @Test
    //    @Ignore
    //    public void test() {
    //        TestMessage request = TestUtils.randomClientMessage();
    //        TestMessage response = client.testUnary(request);
    ////        TestMessage lastRequest = testService.lastRequest();
    ////        TestMessage lastResponse = testService.lastResponse();
    //        response.toString();
    //    }

    @Test
    public void shouldParseAndSerializeInt32Field() {
        int value = RandomValueGenerator.randomInt();
        TestMessage response = testUnary(newBuilder().setInt32Field(value));
        assertEquals(value, response.getInt32Field());
    }

    @Test
    public void shouldParseAndSerializeSignedInt32Field() {
        int value = RandomValueGenerator.randomSignedInt();
        TestMessage response = testUnary(newBuilder().setSignedInt32Field(value));
        assertEquals(value, response.getSignedInt32Field());
    }

    @Test
    public void shouldParseAndSerializeUnsignedInt32Field() {
        int value = RandomValueGenerator.randomUnsignedInt();
        TestMessage response = testUnary(newBuilder().setUnsignedInt32Field(value));
        assertEquals(value, response.getUnsignedInt32Field());
    }

    @Test
    public void shouldParseAndSerializeInt64Field() {
        long value = RandomValueGenerator.randomLong();
        TestMessage response = testUnary(newBuilder().setInt64Field(value));
        assertEquals(value, response.getInt64Field());
    }

    @Test
    public void shouldParseAndSerializeSignedInt64Field() {
        long value = RandomValueGenerator.randomSignedLong();
        TestMessage response = testUnary(newBuilder().setSignedInt64Field(value));
        assertEquals(value, response.getSignedInt64Field());
    }

    @Test
    public void shouldParseAndSerializeUnsignedInt64Field() {
        long value = RandomValueGenerator.randomUnsignedLong();
        TestMessage response = testUnary(newBuilder().setUnsignedInt64Field(value));
        assertEquals(value, response.getUnsignedInt64Field());
    }

    @Test
    public void shouldParseAndSerializeBoolField() {
        boolean value = RandomValueGenerator.randomBoolean();
        TestMessage response = testUnary(newBuilder().setBoolField(value));
        assertEquals(value, response.getBoolField());
    }

    @Test
    public void shouldParseAndSerializeEnumField() {
        TestEnum value = RandomValueGenerator.randomEnum(TestEnum.class);
        TestMessage response = testUnary(newBuilder().setEnumField(value));
        assertEquals(value, response.getEnumField());
    }

    @Test
    public void shouldParseAndSerializeFixed64Field() {
        long value = RandomValueGenerator.randomLong();
        TestMessage response = testUnary(newBuilder().setFixed64Field(value));
        assertEquals(value, response.getFixed64Field());
    }

    @Test
    public void shouldParseAndSerializeSignedFixed64Field() {
        long value = RandomValueGenerator.randomSignedLong();
        TestMessage response = testUnary(newBuilder().setSignedFixed64Field(value));
        assertEquals(value, response.getSignedFixed64Field());
    }

    @Test
    public void shouldParseAndSerializeDoubleField() {
        double value = RandomValueGenerator.randomDouble();
        TestMessage response = testUnary(newBuilder().setDoubleField(value));
        assertEquals(value, response.getDoubleField(), 0.0);
    }

    @Test
    public void shouldParseAndSerializeStringField() {
        String value = RandomValueGenerator.randomString();
        TestMessage response = testUnary(newBuilder().setStringField(value));
        assertEquals(value, response.getStringField());
    }

    @Test
    public void shouldParseAndSerializeBytesField() {
        byte[] value = RandomValueGenerator.randomBytes();
        TestMessage response = testUnary(newBuilder().setBytesField(ByteString.copyFrom(value)));
        assertArrayEquals(value, response.getBytesField().toByteArray());
    }

    @Test
    public void shouldParseAndSerializeFixed32Field() {
        int value = RandomValueGenerator.randomInt();
        TestMessage response = testUnary(newBuilder().setFixed32Field(value));
        assertEquals(value, response.getFixed32Field());
    }

    @Test
    public void shouldParseAndSerializeSignedFixed32Field() {
        int value = RandomValueGenerator.randomSignedInt();
        TestMessage response = testUnary(newBuilder().setSignedFixed32Field(value));
        assertEquals(value, response.getSignedFixed32Field());
    }

    @Test
    public void shouldParseAndSerializeFloatField() {
        float value = RandomValueGenerator.randomFloat();
        TestMessage response = testUnary(newBuilder().setFloatField(value));
        assertEquals(value, response.getFloatField(), 0.0f);
    }

    @Test
    public void shouldParseAndSerializeAnyField() {
        Foov1.Foo foo = Foov1.Foo.newBuilder()
                .setIntField(RandomValueGenerator.randomInt())
                .setStringField(RandomValueGenerator.randomString())
                .build();
        Any any = Any.newBuilder()
                .setTypeUrl("type.googleapis.com/com.gerardnantel.v1.Foo")
                .setValue(foo.toByteString())
                .build();
        TestMessage response = testUnary(newBuilder().setAnyField(any));
        assertEquals(any, response.getAnyField());
    }

    /**
     * LISTS
     */
    @Test
    public void shouldParseAndSerializeInt32List() {
        List<Integer> list = RandomValueGenerator.randomList(Integer.class);
        TestMessage response = testUnary(newBuilder().addAllInt32List(list));
        assertEquals(list, response.getInt32ListList());
    }

    @Test
    public void shouldParseAndSerializeSignedInt32List() {
        List<Integer> list = RandomValueGenerator.randomList(Integer.class);
        TestMessage response = testUnary(newBuilder().addAllSignedInt32List(list));
        assertEquals(list, response.getSignedInt32ListList());
    }

    @Test
    public void shouldParseAndSerializeSignedUnsignedInt32List() {
        List<Integer> list = RandomValueGenerator.randomList(Integer.class, true);
        TestMessage response = testUnary(newBuilder().addAllUnsignedInt32List(list));
        assertEquals(list, response.getUnsignedInt32ListList());
    }

    @Test
    public void shouldParseAndSerializeInt64List() {
        List<Long> list = RandomValueGenerator.randomList(Long.class);
        TestMessage response = testUnary(newBuilder().addAllInt64List(list));
        assertEquals(list, response.getInt64ListList());
    }

    @Test
    public void shouldParseAndSerializeSignedInt64List() {
        List<Long> list = RandomValueGenerator.randomList(Long.class);
        TestMessage response = testUnary(newBuilder().addAllSignedInt64List(list));
        assertEquals(list, response.getSignedInt64ListList());
    }

    @Test
    public void shouldParseAndSerializeSignedUnsignedInt64List() {
        List<Long> list = RandomValueGenerator.randomList(Long.class, true);
        TestMessage response = testUnary(newBuilder().addAllUnsignedInt64List(list));
        assertEquals(list, response.getUnsignedInt64ListList());
    }

    @Test
    public void shouldParseAndSerializeBooleanList() {
        List<Boolean> list = RandomValueGenerator.randomList(Boolean.class);
        TestMessage response = testUnary(newBuilder().addAllBoolList(list));
        assertEquals(list, response.getBoolListList());
    }

    @Test
    public void shouldParseAndSerializeEnumList() {
        List<TestEnum> list = RandomValueGenerator.randomList(TestEnum.class);
        TestMessage response = testUnary(newBuilder().addAllEnumList(list));
        assertEquals(list, response.getEnumListList());
    }

    @Test
    public void shouldParseAndSerializeFixed64List() {
        List<Long> list = RandomValueGenerator.randomList(Long.class);
        TestMessage response = testUnary(newBuilder().addAllFixed64List(list));
        assertEquals(list, response.getFixed64ListList());
    }

    @Test
    public void shouldParseAndSerializeSignedFixed64List() {
        List<Long> list = RandomValueGenerator.randomList(Long.class);
        TestMessage response = testUnary(newBuilder().addAllSignedFixed64List(list));
        assertEquals(list, response.getSignedFixed64ListList());
    }

    @Test
    public void shouldParseAndSerializeDoubleList() {
        List<Double> list = RandomValueGenerator.randomList(Double.class);
        TestMessage response = testUnary(newBuilder().addAllDoubleList(list));
        assertEquals(list, response.getDoubleListList());
    }

    @Test
    public void shouldParseAndSerializeStringList() {
        List<String> list = RandomValueGenerator.randomList(String.class);
        TestMessage response = testUnary(newBuilder().addAllStringList(list));
        assertEquals(list, response.getStringListList());
    }

    @Test
    public void shouldParseAndSerializeBytesList() {
        List<byte[]> list = RandomValueGenerator.randomList(byte[].class);
        TestMessage response = testUnary(newBuilder()
                .addAllBytesList(list.stream().map(ByteString::copyFrom).collect(Collectors.toList())));
        for (int i = 0; i < list.size(); ++i) {
            assertArrayEquals(list.get(i), response.getBytesListList().get(i).toByteArray());
        }
    }

    @Test
    public void shouldParseAndSerializeFixed32List() {
        List<Integer> list = RandomValueGenerator.randomList(Integer.class);
        TestMessage response = testUnary(newBuilder().addAllFixed32List(list));
        assertEquals(list, response.getFixed32ListList());
    }

    @Test
    public void shouldParseAndSerializeSignedFixed32List() {
        List<Integer> list = RandomValueGenerator.randomList(Integer.class);
        TestMessage response = testUnary(newBuilder().addAllSignedFixed32List(list));
        assertEquals(list, response.getSignedFixed32ListList());
    }

    @Test
    public void shouldParseAndSerializeFloatList() {
        List<Float> list = RandomValueGenerator.randomList(Float.class);
        TestMessage response = testUnary(newBuilder().addAllFloatList(list));
        assertEquals(list, response.getFloatListList());
    }

    /**
     * MAPS
     */
    @Test
    public void shouldParseAndSerializeInt32KeyedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32ByInt32(map));
        assertEquals(map, response.getInt32ByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeSignedInt32KeyedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32BySignedInt32(map));
        assertEquals(map, response.getInt32BySignedInt32Map());
    }

    @Test
    public void shouldParseAndSerializeUnsignedInt32KeyedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32ByUnsignedInt32(map));
        assertEquals(map, response.getInt32ByUnsignedInt32Map());
    }

    @Test
    public void shouldParseAndSerializeInt64KeyedMap() {
        Map<Long, Integer> map = RandomValueGenerator.randomMap(Long.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32ByInt64(map));
        assertEquals(map, response.getInt32ByInt64Map());
    }

    @Test
    public void shouldParseAndSerializeSignedInt64KeyedMap() {
        Map<Long, Integer> map = RandomValueGenerator.randomMap(Long.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32BySignedInt64(map));
        assertEquals(map, response.getInt32BySignedInt64Map());
    }

    @Test
    public void shouldParseAndSerializeUnsignedInt64KeyedMap() {
        Map<Long, Integer> map = RandomValueGenerator.randomMap(Long.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32ByUnsignedInt64(map));
        assertEquals(map, response.getInt32ByUnsignedInt64Map());
    }

    @Test
    public void shouldParseAndSerializeBoolKeyedMap() {
        Map<Boolean, Integer> map = RandomValueGenerator.randomMap(Boolean.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32ByBool(map));
        assertEquals(map, response.getInt32ByBoolMap());
    }

    @Test
    public void shouldParseAndSerializeFixed64KeyedMap() {
        Map<Long, Integer> map = RandomValueGenerator.randomMap(Long.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32ByFixed64(map));
        assertEquals(map, response.getInt32ByFixed64Map());
    }

    @Test
    public void shouldParseAndSerializeSignedFixed64KeyedMap() {
        Map<Long, Integer> map = RandomValueGenerator.randomMap(Long.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32BySignedFixed64(map));
        assertEquals(map, response.getInt32BySignedFixed64Map());
    }

    @Test
    public void shouldParseAndSerializeStringKeyedMap() {
        Map<String, Integer> map = RandomValueGenerator.randomMap(String.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32ByString(map));
        assertEquals(map, response.getInt32ByStringMap());
    }

    @Test
    public void shouldParseAndSerializeFixed32KeyedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32ByFixed32(map));
        assertEquals(map, response.getInt32ByFixed32Map());
    }

    @Test
    public void shouldParseAndSerializeSignedFixed32KeyedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllInt32BySignedFixed32(map));
        assertEquals(map, response.getInt32BySignedFixed32Map());
    }

    @Test
    public void shouldParseAndSerializeUnsignedInt32ValuedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllUnsignedInt32ByInt32(map));
        assertEquals(map, response.getUnsignedInt32ByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeSignedInt32ValuedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllSignedInt32ByInt32(map));
        assertEquals(map, response.getSignedInt32ByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeInt64ValuedMap() {
        Map<Integer, Long> map = RandomValueGenerator.randomMap(Integer.class, Long.class);
        TestMessage response = testUnary(newBuilder().putAllInt64ByInt32(map));
        assertEquals(map, response.getInt64ByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeUnsignedInt64ValuedMap() {
        Map<Integer, Long> map = RandomValueGenerator.randomMap(Integer.class, Long.class);
        TestMessage response = testUnary(newBuilder().putAllUnsignedInt64ByInt32(map));
        assertEquals(map, response.getUnsignedInt64ByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeSignedInt64ValuedMap() {
        Map<Integer, Long> map = RandomValueGenerator.randomMap(Integer.class, Long.class);
        TestMessage response = testUnary(newBuilder().putAllSignedInt64ByInt32(map));
        assertEquals(map, response.getSignedInt64ByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeBooleanValuedMap() {
        Map<Integer, Boolean> map = RandomValueGenerator.randomMap(Integer.class, Boolean.class);
        TestMessage response = testUnary(newBuilder().putAllBoolsByInt32(map));
        assertEquals(map, response.getBoolsByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeEnumValuedMap() {
        Map<Integer, TestEnum> map = RandomValueGenerator.randomMap(Integer.class, TestEnum.class);
        TestMessage response = testUnary(newBuilder().putAllEnumsByInt32(map));
        assertEquals(map, response.getEnumsByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeFixed64ValuedMap() {
        Map<Integer, Long> map = RandomValueGenerator.randomMap(Integer.class, Long.class);
        TestMessage response = testUnary(newBuilder().putAllFixed64ByInt32(map));
        assertEquals(map, response.getFixed64ByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeSignedFixed64ValuedMap() {
        Map<Integer, Long> map = RandomValueGenerator.randomMap(Integer.class, Long.class);
        TestMessage response = testUnary(newBuilder().putAllSignedFixed64ByInt32(map));
        assertEquals(map, response.getSignedFixed64ByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeDoubleValuedMap() {
        Map<Integer, Double> map = RandomValueGenerator.randomMap(Integer.class, Double.class);
        TestMessage response = testUnary(newBuilder().putAllDoublesByInt32(map));
        assertEquals(map, response.getDoublesByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeStringValuedMap() {
        Map<Integer, String> map = RandomValueGenerator.randomMap(Integer.class, String.class);
        TestMessage response = testUnary(newBuilder().putAllStringsByInt32(map));
        assertEquals(map, response.getStringsByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeByteArrayValuedMap() {
        Map<Integer, byte[]> map = RandomValueGenerator.randomMap(Integer.class, byte[].class);

        Map<Integer, ByteString> byteStringMap = new HashMap<>();
        for (Map.Entry<Integer, byte[]> entry : map.entrySet()) {
            byteStringMap.put(entry.getKey(), ByteString.copyFrom(entry.getValue()));
        }
        TestMessage response = testUnary(newBuilder().putAllBytesByInt32(byteStringMap));

        for (Map.Entry<Integer, byte[]> entry : map.entrySet()) {
            ByteString actual = response.getBytesByInt32Map().get(entry.getKey());
            assertArrayEquals(entry.getValue(), actual.toByteArray());
        }
    }

    @Test
    public void shouldParseAndSerializeFixed32ValuedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllFixed32ByInt32(map));
        assertEquals(map, response.getFixed32ByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeSignedFixed32ValuedMap() {
        Map<Integer, Integer> map = RandomValueGenerator.randomMap(Integer.class, Integer.class);
        TestMessage response = testUnary(newBuilder().putAllSignedFixed32ByInt32(map));
        assertEquals(map, response.getSignedFixed32ByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeFloatValuedMap() {
        Map<Integer, Float> map = RandomValueGenerator.randomMap(Integer.class, Float.class);
        TestMessage response = testUnary(newBuilder().putAllFloatsByInt32(map));
        assertEquals(map, response.getFloatsByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeMessageValuedMap() {
        Map<Integer, TestMessage> map = RandomValueGenerator.randomMap(Integer.class, TestMessage.class);
        TestMessage response = testUnary(newBuilder().putAllMessagesByInt32(map));
        assertEquals(map, response.getMessagesByInt32Map());
    }

    @Test
    public void shouldParseAndSerializeOptionalField() {
        int value = RandomValueGenerator.randomInt();
        TestMessage response = testUnary(newBuilder().setOptionalInt32Field(value));
        assertEquals(TestMessage.OptionalIntCase.OPTIONALINT32FIELD, response.getOptionalIntCase());
        assertEquals(value, response.getOptionalInt32Field());
    }

    @Test
    public void shouldIgnoreMissingOptionalField() {
        TestMessage response = testUnary();
        assertEquals(TestMessage.OptionalIntCase.OPTIONALINT_NOT_SET, response.getOptionalIntCase());
    }

    @Test
    public void shouldParseAndSerializeInt32OneOf() {
        int value = RandomValueGenerator.randomInt();
        TestMessage response = testUnary(newBuilder().setInt32OneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.INT32ONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getInt32OneOf());
    }

    @Test
    public void shouldParseAndSerializeSignedInt32OneOf() {
        int value = RandomValueGenerator.randomSignedInt();
        TestMessage response = testUnary(newBuilder().setSignedInt32OneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.SIGNEDINT32ONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getSignedInt32OneOf());
    }

    @Test
    public void shouldParseAndSerializeUnsignedInt32OneOf() {
        int value = RandomValueGenerator.randomUnsignedInt();
        TestMessage response = testUnary(newBuilder().setUnsignedInt32OneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.UNSIGNEDINT32ONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getUnsignedInt32OneOf());
    }

    @Test
    public void shouldParseAndSerializeInt64OneOf() {
        long value = RandomValueGenerator.randomLong();
        TestMessage response = testUnary(newBuilder().setInt64OneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.INT64ONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getInt64OneOf());
    }

    @Test
    public void shouldParseAndSerializeSignedInt64OneOf() {
        long value = RandomValueGenerator.randomSignedLong();
        TestMessage response = testUnary(newBuilder().setSignedInt64OneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.SIGNEDINT64ONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getSignedInt64OneOf());
    }

    @Test
    public void shouldParseAndSerializeUnsignedInt64OneOf() {
        long value = RandomValueGenerator.randomUnsignedLong();
        TestMessage response = testUnary(newBuilder().setUnsignedInt64OneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.UNSIGNEDINT64ONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getUnsignedInt64OneOf());
    }

    @Test
    public void shouldParseAndSerializeBoolOneOf() {
        boolean value = RandomValueGenerator.randomBoolean();
        TestMessage response = testUnary(newBuilder().setBoolOneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.BOOLONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getBoolOneOf());
    }

    @Test
    public void shouldParseAndSerializeEnumOneOf() {
        TestEnum value = RandomValueGenerator.randomEnum(TestEnum.class);
        TestMessage response = testUnary(newBuilder().setEnumOneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.ENUMONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getEnumOneOf());
    }

    @Test
    public void shouldParseAndSerializeFixed64OneOf() {
        long value = RandomValueGenerator.randomLong();
        TestMessage response = testUnary(newBuilder().setFixed64OneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.FIXED64ONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getFixed64OneOf());
    }

    @Test
    public void shouldParseAndSerializeSignedFixed64OneOf() {
        long value = RandomValueGenerator.randomSignedLong();
        TestMessage response = testUnary(newBuilder().setSignedFixed64OneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.SIGNEDFIXED64ONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getSignedFixed64OneOf());
    }

    @Test
    public void shouldParseAndSerializeDoubleOneOf() {
        double value = RandomValueGenerator.randomDouble();
        TestMessage response = testUnary(newBuilder().setDoubleOneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.DOUBLEONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getDoubleOneOf(), 0.0);
    }

    @Test
    public void shouldParseAndSerializeStringOneOf() {
        String value = RandomValueGenerator.randomString();
        TestMessage response = testUnary(newBuilder().setStringOneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.STRINGONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getStringOneOf());
    }

    @Test
    public void shouldParseAndSerializeBytesOneOf() {
        byte[] value = RandomValueGenerator.randomBytes();
        TestMessage response = testUnary(newBuilder().setBytesOneOf(ByteString.copyFrom(value)));
        assertEquals(TestMessage.AllFieldsUnionCase.BYTESONEOF, response.getAllFieldsUnionCase());
        assertArrayEquals(value, response.getBytesOneOf().toByteArray());
    }

    @Test
    public void shouldParseAndSerializeFixed32OneOf() {
        int value = RandomValueGenerator.randomInt();
        TestMessage response = testUnary(newBuilder().setFixed32OneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.FIXED32ONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getFixed32OneOf());
    }

    @Test
    public void shouldParseAndSerializeSignedFixed32OneOf() {
        int value = RandomValueGenerator.randomSignedInt();
        TestMessage response = testUnary(newBuilder().setSignedFixed32OneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.SIGNEDFIXED32ONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getSignedFixed32OneOf());
    }

    @Test
    public void shouldParseAndSerializeFloatOneOf() {
        float value = RandomValueGenerator.randomFloat();
        TestMessage response = testUnary(newBuilder().setFloatOneOf(value));
        assertEquals(TestMessage.AllFieldsUnionCase.FLOATONEOF, response.getAllFieldsUnionCase());
        assertEquals(value, response.getFloatOneOf(), 0.0f);
    }

    @Test
    public void shouldParseAndSerializeAnyOneOf() {
        Foov2.Foo foo = Foov2.Foo.newBuilder()
                .setIntField(RandomValueGenerator.randomInt())
                .setStringField(RandomValueGenerator.randomString())
                .build();
        Any any = Any.newBuilder()
                .setTypeUrl("type.googleapis.com/com.gerardnantel.v2.Foo")
                .setValue(foo.toByteString())
                .build();
        TestMessage response = testUnary(newBuilder().setAnyOneOf(any));
        assertEquals(TestMessage.AllFieldsUnionCase.ANYONEOF, response.getAllFieldsUnionCase());
        assertEquals(any, response.getAnyOneOf());
    }

    /**
     * DEFAULTS
     */
    @Test
    public void shouldDefaultIntegerFieldsToZero() {
        TestMessage response = testUnary();

        assertEquals(0, response.getInt32Field());
        assertEquals(0, response.getSignedInt32Field());
        assertEquals(0, response.getUnsignedInt32Field());
        assertEquals(0, response.getFixed32Field());
        assertEquals(0, response.getSignedFixed32Field());

        assertEquals(0, response.getOptionalInt32Field());
        assertEquals(0, response.getInt32OneOf());
        assertEquals(0, response.getUnsignedInt32OneOf());
        assertEquals(0, response.getSignedInt32OneOf());
        assertEquals(0, response.getFixed32OneOf());
        assertEquals(0, response.getSignedFixed32OneOf());
    }

    @Test
    public void shouldDefaultLongFieldsToZero() {
        TestMessage response = testUnary();

        assertEquals(0L, response.getInt64Field());
        assertEquals(0L, response.getSignedInt64Field());
        assertEquals(0L, response.getUnsignedInt64Field());
        assertEquals(0L, response.getFixed64Field());
        assertEquals(0L, response.getSignedFixed64Field());

        assertEquals(0L, response.getInt64OneOf());
        assertEquals(0L, response.getSignedInt64OneOf());
        assertEquals(0L, response.getUnsignedInt64OneOf());
        assertEquals(0L, response.getFixed64OneOf());
        assertEquals(0L, response.getSignedFixed64OneOf());
    }

    @Test
    public void shouldDefaultRealNumberFieldsToZero() {
        TestMessage response = testUnary();
        assertEquals(0.0f, response.getFloatField(), 0.0f);
        assertEquals(0.0, response.getDoubleField(), 0.0);
        assertEquals(0.0f, response.getFloatOneOf(), 0.0f);
        assertEquals(0.0, response.getDoubleOneOf(), 0.0);
    }

    @Test
    public void shouldDefaultBooleanFieldsToFalse() {
        TestMessage response = testUnary();
        assertFalse(response.getBoolField());
        assertFalse(response.getBoolOneOf());
    }

    @Test
    public void shouldDefaultEnumFieldsToOrdinalZero() {
        TestMessage response = testUnary();
        assertEquals(TestEnum.FIRST_VALUE, response.getEnumField());
        assertEquals(TestEnum.FIRST_VALUE, response.getEnumOneOf());
    }

    @Test
    public void shouldDefaultStringFieldsToEmpty() {
        TestMessage response = testUnary();
        assertEquals("", response.getStringField());
        assertEquals("", response.getStringOneOf());
    }

    @Test
    public void shouldDefaultByteArrayFieldsToEmpty() {
        TestMessage response = testUnary();
        assertArrayEquals(new byte[] {}, response.getBytesField().toByteArray());
        assertArrayEquals(new byte[] {}, response.getBytesOneOf().toByteArray());
    }

    @Test
    public void shouldDefaultAnyFieldsToDefaultInstance() {
        TestMessage response = testUnary();
        assertSame(Any.getDefaultInstance(), response.getAnyField());
        assertSame(Any.getDefaultInstance(), response.getAnyOneOf());
    }

    @Test
    public void shouldDefaultListFieldsToEmpty() {
        TestMessage response = testUnary();
        assertEquals(Collections.emptyList(), response.getInt32ListList());
        assertEquals(Collections.emptyList(), response.getSignedInt32ListList());
        assertEquals(Collections.emptyList(), response.getUnsignedInt32ListList());
        assertEquals(Collections.emptyList(), response.getInt64ListList());
        assertEquals(Collections.emptyList(), response.getSignedInt64ListList());
        assertEquals(Collections.emptyList(), response.getUnsignedInt64ListList());
        assertEquals(Collections.emptyList(), response.getBoolListList());
        assertEquals(Collections.emptyList(), response.getEnumListList());
        assertEquals(Collections.emptyList(), response.getFixed64ListList());
        assertEquals(Collections.emptyList(), response.getSignedFixed64ListList());
        assertEquals(Collections.emptyList(), response.getDoubleListList());
        assertEquals(Collections.emptyList(), response.getStringListList());
        assertEquals(Collections.emptyList(), response.getBytesListList());
        assertEquals(Collections.emptyList(), response.getFixed32ListList());
        assertEquals(Collections.emptyList(), response.getSignedFixed32ListList());
        assertEquals(Collections.emptyList(), response.getFloatListList());
    }

    @Test
    @SuppressWarnings("AssertEqualsBetweenInconvertibleTypes")
    public void shouldDefaultMapFieldsToNull() {
        TestMessage response = testUnary();

        assertEquals(Collections.emptyMap(), response.getInt32ByInt32Map());
        assertEquals(Collections.emptyMap(), response.getInt32ByUnsignedInt32Map());
        assertEquals(Collections.emptyMap(), response.getInt32BySignedInt32Map());
        assertEquals(Collections.emptyMap(), response.getInt32ByInt64Map());
        assertEquals(Collections.emptyMap(), response.getInt32ByUnsignedInt64Map());
        assertEquals(Collections.emptyMap(), response.getInt32BySignedInt64Map());
        assertEquals(Collections.emptyMap(), response.getInt32ByBoolMap());
        assertEquals(Collections.emptyMap(), response.getInt32ByFixed64Map());
        assertEquals(Collections.emptyMap(), response.getInt32BySignedFixed64Map());
        assertEquals(Collections.emptyMap(), response.getInt32ByStringMap());
        assertEquals(Collections.emptyMap(), response.getInt32ByFixed32Map());
        assertEquals(Collections.emptyMap(), response.getInt32BySignedFixed32Map());

        assertEquals(Collections.emptyMap(), response.getUnsignedInt32ByInt32Map());
        assertEquals(Collections.emptyMap(), response.getSignedInt32ByInt32Map());
        assertEquals(Collections.emptyMap(), response.getInt64ByInt32Map());
        assertEquals(Collections.emptyMap(), response.getUnsignedInt64ByInt32Map());
        assertEquals(Collections.emptyMap(), response.getSignedInt64ByInt32Map());
        assertEquals(Collections.emptyMap(), response.getBoolsByInt32Map());
        assertEquals(Collections.emptyMap(), response.getEnumsByInt32Map());
        assertEquals(Collections.emptyMap(), response.getFixed64ByInt32Map());
        assertEquals(Collections.emptyMap(), response.getSignedFixed64ByInt32Map());
        assertEquals(Collections.emptyMap(), response.getDoublesByInt32Map());
        assertEquals(Collections.emptyMap(), response.getStringsByInt32Map());
        assertEquals(Collections.emptyMap(), response.getBytesByInt32Map());
        assertEquals(Collections.emptyMap(), response.getFixed32ByInt32Map());
        assertEquals(Collections.emptyMap(), response.getSignedFixed32ByInt32Map());
        assertEquals(Collections.emptyMap(), response.getFloatsByInt32Map());
        assertEquals(Collections.emptyMap(), response.getMessagesByInt32Map());
    }

    private TestMessage testUnary() {
        return testUnary(newBuilder());
    }

    private TestMessage testUnary(TestMessage.Builder requestBuilder) {
        return client.testUnary(requestBuilder.build());
    }

    private static TestMessage.Builder newBuilder() {
        return TestMessage.newBuilder();
    }
}
