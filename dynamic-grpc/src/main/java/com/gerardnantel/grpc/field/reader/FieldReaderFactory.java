package com.gerardnantel.grpc.field.reader;

import com.gerardnantel.grpc.field.BinaryFieldType;
import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.message.MessageParserRegistry;
import com.google.protobuf.ExtensionRegistryLite;
import java.lang.reflect.Type;

/**
 * Selects a protobuf field reader from field metadata.
 */
public class FieldReaderFactory {
    private static final Int32FieldReader int32FieldReader = new Int32FieldReader();
    private static final SInt32FieldReader sInt32FieldReader = new SInt32FieldReader();
    private static final UInt32FieldReader uInt32FieldReader = new UInt32FieldReader();
    private static final Int64FieldReader int64FieldReader = new Int64FieldReader();
    private static final SInt64FieldReader sInt64FieldReader = new SInt64FieldReader();
    private static final UInt64FieldReader uInt64FieldReader = new UInt64FieldReader();
    private static final BoolFieldReader boolFieldReader = new BoolFieldReader();
    private static final FloatFieldReader floatFieldReader = new FloatFieldReader();
    private static final DoubleFieldReader doubleFieldReader = new DoubleFieldReader();
    private static final StringFieldReader stringFieldReader = new StringFieldReader();
    private static final BytesFieldReader bytesFieldReader = new BytesFieldReader();
    private static final ByteStringFieldReader byteStringFieldReader = new ByteStringFieldReader();
    private static final ByteBufferFieldReader byteBufferFieldReader = new ByteBufferFieldReader();
    private static final Fixed32FieldReader fixed32FieldReader = new Fixed32FieldReader();
    private static final Fixed64FieldReader fixed64FieldReader = new Fixed64FieldReader();

    private final MessageParserRegistry messageParserRegistry;
    private final ExtensionRegistryLite extensionRegistry;

    public FieldReaderFactory(MessageParserRegistry messageParserRegistry, ExtensionRegistryLite extensionRegistry) {
        this.messageParserRegistry = messageParserRegistry;
        this.extensionRegistry = extensionRegistry;
    }

    @SuppressWarnings("unchecked")
    public <FieldType> IFieldReader<FieldType> create(FieldMetadata field) {
        switch (field.getProtoBufType()) {
            case Int32:
                return (IFieldReader<FieldType>) int32FieldReader;
            case SInt32:
                return (IFieldReader<FieldType>) sInt32FieldReader;
            case UInt32:
                return (IFieldReader<FieldType>) uInt32FieldReader;
            case Int64:
                return (IFieldReader<FieldType>) int64FieldReader;
            case SInt64:
                return (IFieldReader<FieldType>) sInt64FieldReader;
            case UInt64:
                return (IFieldReader<FieldType>) uInt64FieldReader;
            case Bool:
                return (IFieldReader<FieldType>) boolFieldReader;
            case Enum:
                return new EnumFieldReader<>(field);
            case Float:
                return (IFieldReader<FieldType>) floatFieldReader;
            case Double:
                return (IFieldReader<FieldType>) doubleFieldReader;
            case String:
                return (IFieldReader<FieldType>) stringFieldReader;
            case Bytes:
                return (IFieldReader<FieldType>) bytesReader(field);
            case Message:
                if (field.isAny()) {
                    return createAnyMessageFieldReader(field.getEffectiveResolvedType());
                }
                return createMessageFieldReader(field.getEffectiveResolvedType());
            case Fixed32:
            case SFixed32:
                return (IFieldReader<FieldType>) fixed32FieldReader;
            case Fixed64:
            case SFixed64:
                return (IFieldReader<FieldType>) fixed64FieldReader;
            default:
                throw new IllegalStateException("Unhandled field protobuf type " + field.getProtoBufType());
        }
    }

    private static IFieldReader<?> bytesReader(FieldMetadata field) {
        return switch (BinaryFieldType.forField(field)) {
            case BYTE_ARRAY -> bytesFieldReader;
            case BYTE_STRING -> byteStringFieldReader;
            case BYTE_BUFFER -> byteBufferFieldReader;
        };
    }

    private <FieldType> IFieldReader<FieldType> createAnyMessageFieldReader(Type messageType) {
        return new AnyMessageFieldReader<>(messageParserRegistry.getForType(messageType), extensionRegistry);
    }

    private <FieldType> IFieldReader<FieldType> createMessageFieldReader(Type messageType) {
        return new MessageFieldReader<>(messageParserRegistry.getForType(messageType), extensionRegistry);
    }
}
