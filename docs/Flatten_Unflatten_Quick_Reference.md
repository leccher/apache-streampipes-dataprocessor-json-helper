# JSON Flattener & Unflattener
## Quick Reference (StreamPipes)

---

## Purpose

Apache StreamPipes processes events as:

```
Map<String, Object>
```

Nested JSON must be flattened to be processed reliably and later restored
without information loss.

---

## Core Invariant

```
unflatten(flatten(x)) ≡ x
```

---

## Configuration Parameters

Both processors MUST use the same configuration.

If used together, Flattener parameters override Unflattener to prevent disasters.

### Level separator

```
level_separator = "__"
```

---

### Array postfix

```
prefix_arrays = "@@"
```

---

## Array Encoding Rule ✅

> **The array postfix is applied to the ELEMENT NAME.**

Canonical form:

```
@@<elementName>__<index>
```

Examples:

```
@@values__0
@@values__1
```

---

## Path Grammar

| Segment | Meaning |
|-------|--------|
| `key` | Object property |
| `key@@__<n>` | Array element |

---

## Root Rules (StreamPipes)

- Root is always a JSON object
- Root segments must never contain `@@`
- Arrays only exist as values

---

## Node Rules

### Object Node
- ✅ access child via key
- ❌ access via array postfix

### Array Node
- ✅ access element via index
- ❌ access via object key

---

## Errors

Invalid structures are rejected with `PathContextException`.

---

## Tests

Tests are provided, either unit, roundtrip and stress. You can find them in src/test

---


## Icon

Extension Components are provided with two icons created using Gimp. Original file is in the root folder (icon.xcf)

---


## Dockering

Extension has its Dockerfile and a docker-compose.yml. If you run the continer on the same network, everything works fine as is, otherway you have to open some ports on Apche StreamPipes backend.

Check **COMPOSE_PROJECT_NAME** property in ''.env'' file and network name in **docker-compose.yml**.

---

## Key Takeaway

> **Arrays are flattened by annotating the property name — never the index.**
> **StreamPipes events always have an object root.**

---
