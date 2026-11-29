package com.gerardnantel.grpc.field.writer;

import com.google.protobuf.CodedOutputStream;
import java.io.IOException;
import org.apache.commons.lang3.StringUtils;

/**
 * Writes Java values using protobuf string encoding.
 */
public class StringFieldWriter implements IFieldWriter<String> {
    @Override
    public String getDefaultValue() {
        return StringUtils.EMPTY;
    }

    @Override
    public void write(String value, CodedOutputStream output) throws IOException {
        output.writeStringNoTag(value);
    }

    @Override
    public int getSerializedSize(String value) {
        return CodedOutputStream.computeStringSizeNoTag(value);
    }
}
