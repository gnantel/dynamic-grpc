package com.gerardnantel.grpc.field.writer;

import com.gerardnantel.grpc.field.FieldMetadata;
import com.gerardnantel.grpc.message.MessageWriterRegistry;
import java.lang.reflect.Type;

/**
 * Selects a protobuf value writer from field metadata.
 */
public class FieldWriterFactory {
    private static final Int32FieldWriter int32FieldWriter = new Int32FieldWriter();
    private static final SInt32FieldWriter sInt32FieldWriter = new SInt32FieldWriter();
    private static final UInt32FieldWriter uInt32FieldWriter = new UInt32FieldWriter();
    private static final Int64FieldWriter int64FieldWriter = new Int64FieldWriter();
    private static final SInt64FieldWriter sInt64FieldWriter = new SInt64FieldWriter();
    private static final UInt64FieldWriter uInt64FieldWriter = new UInt64FieldWriter();
    private static final BoolFieldWriter boolFieldWriter = new BoolFieldWriter();
    private static final FloatFieldWriter floatFieldWriter = new FloatFieldWriter();
    private static final DoubleFieldWriter doubleFieldWriter = new DoubleFieldWriter();
    private static final StringFieldWriter stringFieldWriter = new StringFieldWriter();
    private static final BytesFieldWriter bytesFieldWriter = new BytesFieldWriter();
    private static final Fixed32FieldWriter fixed32FieldWriter = new Fixed32FieldWriter();
    private static final Fixed64FieldWriter fixed64FieldWriter = new Fixed64FieldWriter();

    private final MessageWriterRegistry messageWriterRegistry;

    public FieldWriterFactory(MessageWriterRegistry messageWriterRegistry) {
        this.messageWriterRegistry = messageWriterRegistry;
    }

    @SuppressWarnings("unchecked")
    public <FieldType> IFieldWriter<FieldType> create(FieldMetadata field) {
        switch (field.getProtoBufType()) {
            case Int32:
                return (IFieldWriter<FieldType>) int32FieldWriter;
            case SInt32:
                return (IFieldWriter<FieldType>) sInt32FieldWriter;
            case UInt32:
                return (IFieldWriter<FieldType>) uInt32FieldWriter;
            case Int64:
                return (IFieldWriter<FieldType>) int64FieldWriter;
            case SInt64:
                return (IFieldWriter<FieldType>) sInt64FieldWriter;
            case UInt64:
                return (IFieldWriter<FieldType>) uInt64FieldWriter;
            case Bool:
                return (IFieldWriter<FieldType>) boolFieldWriter;
            case Enum:
                return (IFieldWriter<FieldType>) createEnumFieldWriter((Class<Enum>) field.getEffectiveRawType());
            case Float:
                return (IFieldWriter<FieldType>) floatFieldWriter;
            case Double:
                return (IFieldWriter<FieldType>) doubleFieldWriter;
            case String:
                return (IFieldWriter<FieldType>) stringFieldWriter;
            case Bytes:
                // TODO: ByteString and ByteBuffer field parsers?
                return (IFieldWriter<FieldType>) bytesFieldWriter;
            case Message:
                return createMessageFieldWriter(field.getEffectiveResolvedType());
            case Fixed32:
            case SFixed32:
                return (IFieldWriter<FieldType>) fixed32FieldWriter;
            case Fixed64:
            case SFixed64:
                return (IFieldWriter<FieldType>) fixed64FieldWriter;
            default:
                throw new IllegalStateException(
                        "Unhandled field protobuf type "
                                + field.getProtoBufType()
                );
        }
    }

    private <E extends Enum<E>> IFieldWriter<E> createEnumFieldWriter(Class<E> fieldType) {
        return new EnumFieldWriter<>(fieldType);
    }

    private <FieldType> IFieldWriter<FieldType> createMessageFieldWriter(Type messageType) {
        return new MessageFieldWriter<>(messageWriterRegistry.getForType(messageType));
    }
}
