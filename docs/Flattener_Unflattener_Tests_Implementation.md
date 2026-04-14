
# Flattener / Unflattener – Test Implementation Guide

## Overview

This document describes the **testing strategy and supporting infrastructure**
used to verify the correctness of the JSON Flattener and JSON Unflattener
Data Processors in Apache StreamPipes.

Tests are designed to:
- validate correctness against the StreamPipes event model
- ensure contract compliance between flattener and unflattener
- provide expressive and reusable utilities
- remain independent from the StreamPipes runtime

---

## Testing Philosophy

StreamPipes events are always represented as:

```java
Event.getRaw() → Map<String, Object>
```

As a consequence:
- the JSON root is **always an object**
- all keys are strings
- arrays are allowed **only as values**
- root arrays and primitives are out of scope

All test data follows these constraints strictly.

---

## Test Wrappers for Data Processors

To simplify testing, each Data Processor (Flattener and Unflattener) is
accompanied by a **dedicated Test Wrapper**.

### Why Test Wrappers

Data Processors normally depend on:
- runtime lifecycle
- framework wiring
- StreamPipes-specific APIs

The wrappers:
- expose core logic via plain Java methods
- remove runtime dependencies
- allow deterministic unit tests
- keep production code unchanged

This ensures that the logic being tested is **exactly the same** as in
production.

---

## JsonUtils

All reusable test logic is centralized in the utility class:

```
org.streampipes.processor.pe.jsoUnflattener.JsonUtils
```

Characteristics:
- final class
- private constructor
- only static methods
- deterministic random generator (fixed seed)

The utilities cover:
- StreamPipes-compliant JSON generation
- nested structure navigation
- flattened path construction
- flattened value access
- semantic JSON assertions

---

## Common Test Patterns

The following patterns are used consistently across Flattener and Unflattener tests.

### JUnit tests.

In `pom.xml` some test profiles are ready for testing base features (`unit`), or `flattener` or `unflattener` specific features grouped by tags.

```Shell
mvn test -Pflattener
```

For running single test use:

```Shell
mvn test -Dtest=TestClassName#testMethod
```

### 1. Round-Trip Invariant Test

Verifies the core invariant:

```
unflatten(flatten(x)) ≡ x
```

Example:

```java
Map<String, Object> original = JsonUtils.generateRandomStructure(4, 3);

Map<String, Object> flattened = flattenerWrapper.flatten(original);
Map<String, Object> rebuilt = unflattenerWrapper.unflatten(flattened);

JsonUtils.assertEqualsJson(original, rebuilt);
```

---

### 2. Direct Flattened Value Verification

Checks that a specific flattened path contains the correct value.

```java
Object expected = JsonUtils.getElementNested(
    original,
    "sensor", "values", 1
);

Object flattenedValue = JsonUtils.getElementFlatten(
    flattened,
    "__",
    "@@",
    "sensor", "values", 1
);

assertEquals(expected, flattenedValue);
```

---

### 3. Path Grammar Validation

Ensures flattened keys follow the contract grammar
(element-name annotated with array postfix).

```java
String path = JsonUtils.getPathFlatten(
    original,
    "__",
    "@@",
    "items", 0, "id"
);

assertEquals("items@@__0__id", path);
```

---

### 4. Error Condition Testing

Verifies that invalid structures or paths fail explicitly.

```java
assertThrows(PathContextException.class, () -> {
    unflattenerWrapper.unflatten(invalidFlattenedMap);
});
```

---

## Conceptual Diagram: Flatten ↔ Unflatten

```
      +------------------+
      |  Nested JSON     |
      |  (Map/List)      |
      +------------------+
               |
               |  flatten()
               v
      +------------------+
      |  Flattened Map   |
      |  Map<String,Obj> |
      +------------------+
               |
               |  unflatten()
               v
      +------------------+
      |  Rebuilt JSON    |
      |  (Map/List)      |
      +------------------+

Invariant: unflatten(flatten(x)) ≡ x
```

The flattened map acts as a **lossless intermediate representation** that
encodes structure using deterministic path grammar.

---

## JSON Equality Assertions

JSON comparisons use **semantic equality**, not strict textual equality:

```java
assertThatJson(first).isEqualTo(second);
```

This avoids false negatives due to:
- key ordering
- formatting
- internal map implementations

`JsonUtils.assertEqualsJson` wraps this comparison and improves
failure diagnostics.

---

## Summary

The Flattener / Unflattener test infrastructure provides:

- ✅ deterministic random testing
- ✅ clear separation from runtime concerns
- ✅ reusable, expressive utilities
- ✅ strict StreamPipes compliance
- ✅ readable and maintainable tests

This setup ensures long-term stability and confidence in the flatten/unflatten
logic as the project evolves.
