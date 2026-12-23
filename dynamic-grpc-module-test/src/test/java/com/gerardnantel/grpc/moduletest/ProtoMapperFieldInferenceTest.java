package com.gerardnantel.grpc.moduletest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.gerardnantel.grpc.mapper.ProtoMapper;
import com.gerardnantel.grpc.moduletest.FieldInferenceFixture.Profile;
import com.gerardnantel.grpc.moduletest.FieldInferenceFixture.ProfileService;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.Descriptors.FileDescriptor;
import com.google.protobuf.DynamicMessage;
import com.google.protobuf.TextFormat;
import com.google.protobuf.UnknownFieldSet;
import io.grpc.MethodDescriptor;
import org.junit.Test;

/** Verifies descriptor numbers, explicit overrides and Java-only state through the public mapper. */
public class ProtoMapperFieldInferenceTest {
    @Test
    public void infersExactAndConvertedNamesWithoutOverridingExplicitNumbers() throws Exception {
        FileDescriptor file = schema("display_name", "");
        var method = bind(new ProtoMapper(ProtoSchema.from(file)));
        DynamicMessage request = request(file);

        Profile parsed = method.parseRequest(request.toByteString().newInput());

        assertEquals("Alex", parsed.displayName);
        assertEquals("A1", parsed.details.postal_code);
        assertEquals("unit", parsed.details.addressLine2Label);
        assertEquals("floor", parsed.details.address_line3text);
        assertEquals("release", parsed.details.version42Name);
        assertEquals(41, parsed.count);
        assertEquals(12, parsed.previousCount);
        assertEquals("local", parsed.localState);
        assertEquals(UnknownFieldSet.getDefaultInstance(), parsed.unmapped);
        assertEquals(request, DynamicMessage.parseFrom(request.getDescriptorForType(), method.streamResponse(parsed)));
    }

    private static FileDescriptor schema(String displayField, String extraField) throws Exception {
        FileDescriptorProto.Builder file = FileDescriptorProto.newBuilder();
        TextFormat.merge("""
                name: "profile.proto"
                package: "test"
                message_type {
                  name: "Profile"
                  field { name: "total" number: 7 type: TYPE_INT32 }
                  field { name: "count" number: 13 type: TYPE_INT32 }
                  field { name: "details" number: 24 type_name: ".test.Details" }
                  field { name: "%s" number: 31 type: TYPE_STRING }
                  %s
                }
                message_type {
                  name: "Details"
                  field { name: "postalCode" number: 5 type: TYPE_STRING }
                  field { name: "address_line2label" number: 6 type: TYPE_STRING }
                  field { name: "addressLine3Text" number: 7 type: TYPE_STRING }
                  field { name: "version42name" number: 8 type: TYPE_STRING }
                }
                service {
                  name: "ProfileService"
                  method { name: "Echo" input_type: ".test.Profile" output_type: ".test.Profile" }
                }
                """.formatted(displayField, extraField), file);
        return FileDescriptor.buildFrom(file.build(), new FileDescriptor[0]);
    }

    @SuppressWarnings("unchecked")
    private static MethodDescriptor<Profile, Profile> bind(ProtoMapper mapper) {
        var service = mapper.createBindableService(new ProfileService()).bindService();
        return (MethodDescriptor<Profile, Profile>) service.getMethods().iterator().next().getMethodDescriptor();
    }

    private static DynamicMessage request(FileDescriptor file) throws Exception {
        var request = DynamicMessage.newBuilder(file.findMessageTypeByName("Profile"));
        TextFormat.merge("""
                total: 41 count: 12 display_name: 'Alex'
                details { postalCode: 'A1' address_line2label: 'unit' addressLine3Text: 'floor' version42name: 'release' }
                """, request);
        return request.build();
    }

    @Test
    public void requiresAnExplicitNumberWhenTwoSpellingsMatch() throws Exception {
        FileDescriptor file = schema("display_name", "field { name: 'displayName' number: 32 type: TYPE_STRING }");
        assertBindingFailure(file, "ambiguous", "display_name", "@ProtoField");
    }

    private static void assertBindingFailure(FileDescriptor file, String... details) {
        ProtoMapper mapper = new ProtoMapper(ProtoSchema.from(file));
        var failure = assertThrows(IllegalArgumentException.class, () -> bind(mapper));
        String message = failure.getMessage();
        assertTrue(message, message.contains(Profile.class.getName() + ".displayName"));
        assertTrue(message, message.contains("test.Profile"));
        for (String detail : details) {
            assertTrue(message, message.contains(detail));
        }
    }

    @Test
    public void rejectsUnmatchedFieldsInsteadOfDroppingThem() throws Exception {
        assertBindingFailure(schema("other_name", ""), "no matching field", "@ProtoField", "transient");
        assertBindingFailure(schema("DISPLAY_NAME", ""), "no matching field", "@ProtoField", "transient");
    }

    @Test
    public void usesOnlyExplicitNumbersWithoutSchema() throws Exception {
        DynamicMessage request = request(schema("display_name", ""));
        Profile parsed = bind(new ProtoMapper()).parseRequest(request.toByteString().newInput());

        assertNull(parsed.displayName);
        assertNull(parsed.details);
        assertEquals(41, parsed.count);
        assertEquals(12, parsed.previousCount);
        assertTrue(parsed.unmapped.hasField(31));
    }
}
