# Flatten ↔ Unflatten Contract
## (Array Annotation on Element Name – StreamPipes‑Compliant v 0.99.0)

---

## 1. Purpose

This document defines the **authoritative and symmetric contract** governing the
flattening and unflattening of JSON‑like structures in **Apache StreamPipes**.

The core invariant is:

```
unflatten(flatten(x)) ≡ x
```

where `≡` denotes **semantic (structural) equivalence**, not textual equality.

---

## 2. Domain Constraints (StreamPipes)

This contract applies **only** to JSON structures representable as
StreamPipes events:

```
Event.getRaw() → Map<String, Object>
```

Therefore:
- The JSON **root is always an object**
- All keys are **strings**
- Arrays are allowed **only as values**, never as root

Root arrays and root primitives are **out of scope**.

---

## 3. Supported Value Model

```
Value :=
  null
| String
| Number
| Boolean
| Map<String, Value>
| List<Value>
```

Unsupported:
- root arrays
- root primitives
- non‑string map keys
- custom Java objects

---

## 4. Path Grammar

Flattened keys encode navigation paths through a deterministic grammar.

### 4.1 Level separator

```
level_separator = "__"
```

---

## 5. Array prefix Grammar ✅

### 5.1 Array prefix

```
prefix_arrays = "@@"
```

### 5.2 Canonical Encoding (IMPORTANT)

> **The array prefix is applied to the ELEMENT NAME, not to the index.**

Canonical form:

```
<elementName>@@__<index>
```

Where:
- `<elementName>` is the JSON object property name
- `<index>` is a non‑negative integer

Examples:

```
@@values__0
@@values__1
@@items__12
```

---

## 6. Segment Semantics

| Segment Form | Meaning |
|-------------|--------|
| `key` | Object property |
| `@@key__<n>` | Array element `n` of `key` |

A segment represents an array access **if and only if** the element name ends
with the array prefix (`@@`).

---

## 7. Root Rules ✅

Due to StreamPipes constraints:

- Root is always a JSON object
- Root‑level segments MUST NOT contain `@@`

Invalid:

```
@@__0
```

---

## 8. Node‑Type Consistency Rules

Validation is applied **per node**, not per depth.

### Object Node (`{}`)
- ✅ child via `key`
- ❌ child via `@@`

### Array Node (`[]`)
- ✅ child via index
- ❌ child via object key

### Primitive Node
- ❌ cannot have children

---

## 9. Array Semantics

- Arrays may be sparse
- Missing indices must be filled with `null`
- Reconstruction is index‑based

Example:

```
@@values__3 = "x"
```

Rebuilds as:

```json
{ "values": [null, null, null, "x"] }
```

---

## 10. Leaf Rules

- Only the final path segment may hold a value
- A node cannot be both container and value

Invalid:

```
a = 1
a__b = 2
```

---

## 11. Validation Responsibilities

Flatten and Unflatten must symmetrically enforce:

- correct placement of `@@` on element names
- numeric indices
- object‑only root
- valid parent → child transitions

---

## 12. Error Semantics

All violations MUST raise a **domain‑specific unchecked exception**
(e.g. `PathContextException`) containing:

- processing phase
- offending flattened path
- precise reason

---

## 13. Normative Summary ✅

> ✅ Array prefix applies to the element name
> ✅ Indices follow the level_separator
> ✅ Root is always an object
> ❌ Root arrays are not representable in StreamPipes
> ✅ Node behavior depends on parent type

This document is the **authoritative specification** for the
JSON Flattener / Unflattener extension.
