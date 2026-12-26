package com.gerardnantel.grpc.field;

import com.gerardnantel.grpc.ProtoField;

/**
 * Carries a decoded protobuf map key and value.
 */
public class MapEntry<KeyType, ValueType> {
    @ProtoField(1)
    private KeyType key;

    @ProtoField(2)
    private ValueType value;

    public KeyType getKey() {
        return key;
    }

    public ValueType getValue() {
        return value;
    }
}
