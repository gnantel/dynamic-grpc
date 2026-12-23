package com.gerardnantel.grpc.field.parser;

import com.gerardnantel.grpc.field.setter.IFieldSetter;
import com.google.protobuf.CodedInputStream;
import com.google.protobuf.UnknownFieldSet;
import java.io.IOException;

/**
 * Handles unmapped tags for one message. Skipping needs no state, but retained values must stay local to a single parse, even when a nested
 * message uses the same parser as its parent.
 */
public interface IUnknownFieldParser {
    IUnknownFieldParser DISCARD = CodedInputStream::skipField;

    boolean consume(CodedInputStream input, int tag) throws IOException;

    default void finish(Object message) {
    }

    static IUnknownFieldParser preserving(IFieldSetter<UnknownFieldSet> setter) {
        return new IUnknownFieldParser() {
            private final UnknownFieldSet.Builder values = UnknownFieldSet.newBuilder();

            @Override
            public boolean consume(CodedInputStream input, int tag) throws IOException {
                return values.mergeFieldFrom(tag, input);
            }

            @Override
            public void finish(Object message) {
                setter.set(message, values.build());
            }
        };
    }
}
