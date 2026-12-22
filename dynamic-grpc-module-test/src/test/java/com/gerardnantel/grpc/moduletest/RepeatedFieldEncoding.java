package com.gerardnantel.grpc.moduletest;

import com.google.protobuf.CodedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Encodes repeated-field wire fixtures shared by array and set mapper tests.
 */
final class RepeatedFieldEncoding {
    private RepeatedFieldEncoding() {
    }

    static byte[] encodePackedInts(int... values) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CodedOutputStream codedOutput = CodedOutputStream.newInstance(output);
        for (int value : values) {
            codedOutput.writeInt32NoTag(value);
        }
        codedOutput.flush();
        return output.toByteArray();
    }
}
