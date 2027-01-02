package com.gerardnantel.grpc.field.setter;

/**
 * Assigns a singular value to the current decoding target.
 */
class DefaultFieldSetter<FieldType> implements IFieldSetter<FieldType> {
    private final DecodedFieldAccessor field;

    DefaultFieldSetter(DecodedFieldAccessor field) {
        this.field = field;
    }

    @Override
    public <MessageType> void set(MessageType message, FieldType value) {
        try {
            field.write(message, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
