# Field mappings

Start with the [annotated message example](../README.md#annotated-messages).
Use `@ProtoMessage` on the Java class and `@ProtoField(number)` on each
mapped field unless you use [schema validation](schema-validation.md).

## Message types and writable fields

For ordinary classes the mapper reads and writes fields reflectively, including private fields.
When binding a server request or client response, it checks that mapped fields
can be assigned, including fields of nested messages. Static fields are
rejected. Final fields are rejected unless decoding uses an
[explicit constructor](#immutable-classes), even if a final collection has a
mutable initializer. Final fields are allowed when only serializing a client
request or server response.
`@ProtoMessage(url = "...")` can provide the type name used after the standard
`type.googleapis.com/` prefix. A value already beginning with that exact
prefix is retained; every other value receives the prefix. When `url` is
empty, the mapper uses the fully qualified Java class name after the prefix.

## Immutable classes

Use `@ProtoConstructor` on exactly one constructor to decode an ordinary class
whose mapped fields are final. Annotate every constructor parameter with
`@ProtoField(number)`. Parameter names are ignored, so the mapping is portable
without the compiler's `-parameters` option.

```java
@ProtoMessage
public final class Order {
    @ProtoField(3)
    private final int quantity;
    @ProtoField(1)
    private final String customer;

    @ProtoConstructor
    private Order(
            @ProtoField(1) String customer,
            @ProtoField(3) int quantity) {
        this.quantity = quantity;
        this.customer = customer;
    }
}
```

Each numbered parameter must match exactly one mapped field with the same
resolved Java type, and every mapped field needs one parameter. Fields remain
the serialization source. Constructor order is independent of field
declaration, field-number and wire order.

Binding checks constructor access without invoking it. Open the class's package
in [named modules](../README.md#java-modules). Parsing validates the complete
wire message before invoking the constructor once. A constructor that rejects
its arguments fails decoding.

Constructor parameters may be scalar values or singular nested messages.
Absent primitives receive Java zero or `false`; absent references receive
`null`. Collections, maps, arrays, `oneof`, `Any`, unknown-field parameters and
inherited generic mappings are not supported. The scalar protobuf `bytes`
mapping to `byte[]` is supported; repeated Java arrays are not.

## Java records

Use an `@ProtoMessage` record for a request, response or nested message.
Every decoded component needs a field number (explicit or inferred from a
schema) or must be the [unknown-field target](#unknown-fields).

```java
@ProtoMessage
public record Order(
        @ProtoField(3) int quantity,
        @ProtoField(1) String customer,
        @ProtoField(2) List<String> tags) {
    public Order {
        if (quantity < 0) {
            throw new IllegalArgumentException("Negative quantity");
        }
        tags = tags == null ? List.of() : List.copyOf(tags);
    }
}
```

Binding checks access without running the constructor. Open the record's
package in [named modules](../README.md#java-modules). After parsing, the
mapper calls the canonical constructor once in component order, regardless
of wire order. A constructor that rejects its arguments fails decoding.

Absent primitives receive Java zero or `false`. Absent references, including
collections, maps, arrays and unselected `oneof` members, receive `null`.
An `UnknownFieldSet` component receives an empty set when nothing was retained.
Repeated values and maps follow the same ordering and duplicate rules as
ordinary fields. Use a compact constructor to normalize defaults or make
defensive copies; a record does not make its contents immutable.

## Field numbers

With a `ProtoSchema`, you can omit `@ProtoField` when the Java and protobuf
names match exactly or differ only by `snake_case` and `camelCase` in either
direction. For example, `private String displayName;` maps to `display_name`
using the descriptor's number, not declaration order. As in generated Java,
letters after digits are capitalized (`version42name` becomes `version42Name`).
An explicit `@ProtoField` always wins. If multiple names match, even an
exact match needs an explicit number to disambiguate it.

Every ordinary declared field must match. Mark Java-only state `transient` to
exclude it. Static, synthetic and `UnknownFieldSet` fields are also excluded
from name matching. Scalar encoding, `@OneOf` and `@Any` rules still apply.

## Supported types

- `int`/`Integer`, `long`/`Long`, `boolean`/`Boolean`, `float`/`Float`,
  `double`/`Double`, and `String`
- `byte[]`, protobuf `ByteString`, and `java.nio.ByteBuffer` for protobuf `bytes`
- Java enums mapped by protobuf descriptor name and number
- nested `@ProtoMessage` classes
- repeated fields mapped to `List<T>`, `Set<T>`, or Java arrays
- protobuf maps mapped to `Map<K, V>`
- packed repeated scalar fields
- protobuf `oneof` groups
- protobuf `Any` values

## Numeric encodings

Java numeric types default to the standard protobuf encodings. Apply these
annotations when a different wire encoding is required:

| Java type | Annotations |
| --- | --- |
| `int` / `Integer` | `@UInt32`, `@SInt32`, `@Fixed32`, `@SFixed32` |
| `long` / `Long` | `@UInt64`, `@SInt64`, `@Fixed64`, `@SFixed64` |

The scalar annotations can also be applied to `List` or `Set` element types, array
fields, and map key or value types:

```java
@ProtoField(2)
private List<@UInt32 Integer> identifiers;

@ProtoField(3)
private Map<String, @SInt64 Long> counters;

@ProtoField(4)
@Fixed32
private int[] samples;

@ProtoField(5)
private Set<@UInt32 Integer> uniqueIdentifiers;
```

## Binary values

For immutable bytes, use `com.google.protobuf.ByteString`. The mapper reads and
writes it through protobuf's native API without an intermediate `byte[]` conversion.
Parsing a `ByteBuffer` copies the payload into independent storage and returns a
read-only buffer positioned at zero. Serialization writes only the bytes from
`position()` up to `limit()`, leaving the position, limit and mark unchanged.
Keep the buffer's contents and range stable until serialization finishes.

Absent binary fields keep their Java initializer (normally `null`). Empty
`ByteString` values and buffers with no remaining bytes are omitted for ordinary
singular fields, but retained as repeated elements or selected `oneof` values.

## Arrays

Repeated arrays may use primitive or reference component types, including enum
and mapped message components.
Parsing preserves wire order and duplicates, then assigns one fixed-length
array. Serialization reads elements in array index order. An absent repeated
field leaves the Java field at its default, normally `null`; `null` and empty
arrays both serialize without field values.

`byte[]` maps to a single `bytes` value. Use `byte[][]` for repeated `bytes`.
Other nested arrays and nested collections are not supported.

## Lists and maps

When a field needs mutable storage, the parser uses its resolved declaration:

| Java declaration | Parser-created storage | Order |
| --- | --- | --- |
| `List`, `ArrayList` | `ArrayList` | Wire order, including duplicates |
| `LinkedList` | `LinkedList` | Wire order, including duplicates |
| `Map`, `HashMap` | `HashMap` | Unspecified |
| `LinkedHashMap` | `LinkedHashMap` | First insertion of each key |
| `SortedMap`, `NavigableMap`, `TreeMap` | `TreeMap` | Natural Java key order |

Sorted maps require `String`, `Boolean`, `Integer` or `Long` keys, including
the corresponding protobuf integer encodings. An initialized sorted map
retains its comparator, even when copied. Keys must be mutually comparable;
do not use null keys. Omitted wire keys use the protobuf default (`""`,
`false` or zero). Concurrent maps and incompatible declarations fail at
binding, before any initializer runs.

Decoding appends to existing lists and puts entries into existing maps,
replacing values for matching keys. Mutable initializers keep their identity.
If `add` or `put` throws `UnsupportedOperationException`, the parser copies
the contents into mutable storage on that message and retries once. For
example, `List.of(10)` followed by wire values `20, 30` becomes `[10, 20, 30]`.
Absent fields and empty packed blocks leave initializers untouched. Custom
collections that mutate before throwing are not supported.

## Sets

Repeated sets parse into mutable `LinkedHashSet` instances. The first occurrence
of each value determines iteration order, later equal values are discarded, and
serialization follows the set's iteration order. Duplicate detection uses each
element's `equals` and `hashCode`; mapped message objects without value-based
overrides compare by identity. Supported fields are `Set` declarations or
subtypes that can accept an assigned `LinkedHashSet`. Sorted, concurrent,
immutable, and incompatible custom declaration types fail during mapper
construction, including when no `ProtoSchema` is configured.

On the first decoded element, the parser reuses an existing `LinkedHashSet` or
copies the initial values into one in iteration order. An absent field or an
empty packed block leaves the Java initializer untouched, just as for lists
and arrays. `null` and empty sets serialize without field values.

`Set<byte[]>` is unsupported because Java arrays use identity equality and
therefore cannot collapse equal protobuf `bytes` values. Use `Set<ByteString>`
for content-based equality, or `List<byte[]>` or `byte[][]` to keep duplicates.

## Enums

Using enum values requires a [`ProtoSchema`](schema-validation.md). Java constant names map directly
to protobuf enum value names, so ordinary mappings need no enum annotation.
Apply `@ProtoEnumName("PROTOBUF_NAME")` only when a Java constant intentionally
uses a different name. Protobuf aliases are supported; when several Java
constants map to one number, parsing chooses the first Java constant in
declaration order. A numeric value with no Java mapping fails with
`InvalidProtocolBufferException`.

## `oneof`

With a `ProtoSchema`, the descriptor supplies the `oneof` group when you omit
`@OneOf`. This works whether you specify `@ProtoField` or let the mapper
[infer the field number](#field-numbers). An explicit `@OneOf` must match
the protobuf group name. Synthetic groups for proto3 `optional` fields do
not count as `oneof` groups.

Without a schema, annotate each member explicitly. For example:

```java
@ProtoField(4)
@OneOf(name = "payload")
private String text;

@ProtoField(5)
@OneOf(name = "payload")
private Greeting greeting;
```

With a schema, both `@OneOf` annotations above can be omitted. In either
case use nullable Java types, such as `Integer` instead of `int`. Parsing
a new selection clears the previous one. Set at most one member before
serialization; a selected default such as `""` or `0` is written to the wire.

## `Any`

`ProtoSchema` identifies the `google.protobuf.Any` envelope, but does not
infer the Java payload type or add `@Any`. Choose how to map the field:

- **Keep the envelope:** use the library's `com.gerardnantel.grpc.protobuf.Any`
  type without `@Any` to access the type URL and raw bytes or decode later.
- **Decode a concrete payload:** put `@Any` on each singular mapped payload
  field. With a schema, the payload's descriptor must also be present.

For example, to keep the envelope:

```java
@ProtoField(6)
private com.gerardnantel.grpc.protobuf.Any payload;
```

Alternatively, map the same field to concrete alternatives with distinct
type URLs. Do not combine these same-number alternatives with `@OneOf`:

```java
@ProtoField(6)
@Any
private FirstPayload firstPayload;

@ProtoField(6)
@Any
private SecondPayload secondPayload;
```

## Unknown fields

The parser skips unmapped fields unless the Java message has a place to
retain them. For a proxy or read-modify-write service, declare one field on
each `@ProtoMessage` that needs to forward unknown values:

```java
private com.google.protobuf.UnknownFieldSet unknownFields;
```

The field name doesn't matter and no `ProtoSchema` is required. Inference
ignores static, transient, synthetic and `@ProtoField` members, and final
fields other than record components. If
multiple fields qualify, mark one with `@ProtoUnknownFields` to disambiguate.
The selected field has no number. Parsing assigns an empty set if nothing was retained.
Writing a `null` or empty set emits nothing. When constructing a new response
rather than editing the parsed object, copy the set if you want to forward it.

A decoded `@Any` payload can preserve its own unknown fields, not extra fields
on the enclosing `Any` envelope. Opaque `Any` payloads keep their original
bytes even after `getValue(...)`. Preservation does not relax schema validation
or unknown enum-number checks. Forward the original bytes if exact field
ordering or byte-for-byte replay matters.
