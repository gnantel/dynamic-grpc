package com.gerardnantel.grpc.moduletest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.gerardnantel.grpc.moduletest.ProtoMapperGenericFixture.GenericEchoService;
import com.gerardnantel.grpc.moduletest.ProtoMapperGenericFixture.GenericParent;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.Descriptors.Descriptor;
import com.google.protobuf.Descriptors.FileDescriptor;
import com.google.protobuf.DynamicMessage;
import com.google.protobuf.TextFormat;
import io.grpc.MethodDescriptor;
import java.util.List;
import org.junit.Test;

/**
 * Uses protobuf's dynamic messages as an independent wire-format reference for generic mappings. A mapper-only round trip could hide an
 * incorrect encoding shared by the reader and writer.
 */
public class ProtoMapperGenericTest {
    @Test
    public void resolvesSingularFieldAgainstTheGenericParent() throws Exception {
        GenericParent<Long> parent = roundTrip("single { value: 23 }");

        assertEquals(Long.valueOf(23L), parent.single.value);
        assertNull(parent.unsignedList);
    }

    private static GenericParent<Long> roundTrip(String input) throws Exception {
        FileDescriptor file = genericSchema();
        Descriptor descriptor = file.findMessageTypeByName("GenericParent");
        MethodDescriptor<GenericParent<Long>, GenericParent<Long>> method = bindEcho(file);
        DynamicMessage.Builder request = DynamicMessage.newBuilder(descriptor);
        TextFormat.merge(input, request);
        DynamicMessage expected = request.build();

        GenericParent<Long> parsed = method.parseRequest(expected.toByteString().newInput());
        assertEquals(expected, DynamicMessage.parseFrom(descriptor, method.streamResponse(parsed)));
        return parsed;
    }

    private static FileDescriptor genericSchema() throws Exception {
        FileDescriptorProto.Builder file = FileDescriptorProto.newBuilder();
        TextFormat.merge("""
                name: "generic.proto"
                package: "test"
                message_type {
                  name: "GenericParent"
                  field { name: "single" number: 1 type_name: ".test.Fixed64Box" }
                  field { name: "fixed_values" number: 2 type_name: ".test.Box" label: LABEL_REPEATED }
                  field { name: "nested" number: 3 type_name: ".test.Holder" }
                  field { name: "unsigned_list" number: 4 type_name: ".test.GenericListWrapper" }
                }
                message_type { name: "Fixed64Box" field { name: "value" number: 1 type: TYPE_FIXED64 } }
                message_type { name: "Box" field { name: "value" number: 1 type: TYPE_FIXED64 } }
                message_type { name: "Holder" field { name: "item" number: 1 type_name: ".test.Box" } }
                message_type {
                  name: "GenericListWrapper"
                  field { name: "values" number: 1 type: TYPE_UINT32 label: LABEL_REPEATED }
                }
                service {
                  name: "GenericService"
                  method { name: "Echo" input_type: ".test.GenericParent" output_type: ".test.GenericParent" }
                }
                """, file);
        return FileDescriptor.buildFrom(file.build(), new FileDescriptor[0]);
    }

    @SuppressWarnings("unchecked")
    private static MethodDescriptor<GenericParent<Long>, GenericParent<Long>> bindEcho(FileDescriptor file) {
        var service = new ProtoMapper(ProtoSchema.from(file)).createBindableService(new GenericEchoService());
        return (MethodDescriptor<GenericParent<Long>, GenericParent<Long>>) service.bindService()
                .getMethods()
                .iterator()
                .next()
                .getMethodDescriptor();
    }

    @Test
    public void preservesScalarAnnotationsInsideListElements() throws Exception {
        GenericParent<Long> parent = roundTrip("fixed_values { value: 29 } fixed_values { value: 31 }");

        assertEquals(List.of(29L, 31L), parent.fixedValues.stream().map(box -> box.value).toList());
    }

    @Test
    public void preservesScalarAnnotationsInsideNestedTypeArguments() throws Exception {
        GenericParent<Long> parent = roundTrip("nested { item { value: 37 } }");

        assertEquals(Long.valueOf(37L), parent.nested.item.value);
    }

    @Test
    public void resolvesAnnotatedGenericListValues() throws Exception {
        GenericParent<Long> parent = roundTrip("unsigned_list { values: [4294967295, 7] }");

        assertEquals(List.of(-1, 7), parent.unsignedList.values);
    }
}
