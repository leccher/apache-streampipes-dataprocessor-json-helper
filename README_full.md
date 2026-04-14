
# JSON Flattener & JSON Unflattener
### Apache StreamPipes Extensions

> **Note**: The JSON Unflattener is complementary to the **JSON Flattener**.  
> The two processors are designed to work together and guarantee a symmetric, lossless transformation.

---

## Introduction

The **JSON Flattener** and **JSON Unflattener** are custom data processors for **Apache StreamPipes**.  
They transform event data between **flat key–value structures** and **nested JSON objects**, enabling seamless processing of complex data structures within the StreamPipes event model.

These processors are designed to be used as a pair and guarantee the following invariant:

```
unflatten(flatten(x)) ≡ x
```

---

## Motivation and Problem Statement

Apache StreamPipes processes events using a flat representation:

```
Map<String, Object>
```

This model is efficient for high‑throughput stream processing, but it imposes strict constraints:

- The root element must always be a JSON object
- All keys must be strings
- Arrays may only appear as values and never as the root element

In practice, many sensors, APIs, and external systems emit **nested JSON objects and arrays**, such as:

```json
{
  "sensor": {
    "location": { "lat": 46.06, "lon": 11.12 },
    "values": [12, 15, 14]
  }
}
```

Without a deterministic and reversible mapping:

- Deeply nested fields cannot be referenced easily
- Array elements cannot be addressed uniformly
- Structural information is often lost

This extension solves the problem by introducing a **strict, reversible grammar** that flattens and unflattens JSON structures while remaining fully compliant with the StreamPipes event model.

---

## Overview of the Processors

The extension consists of two complementary processors:

- **JSON Flattener** – Converts nested JSON into a flat map
- **JSON Unflattener** – Restores the original nested JSON structure

Together, they enable lossless round‑trip transformations between hierarchical JSON data and flat StreamPipes events.

---

## JSON Flattener

### Purpose

- Converts nested JSON objects and arrays into flat `Map<String, Object>` structures
- Exposes all elements as first‑class StreamPipes fields
- Allows configuration of path separators and array prefixes

### Example

Configuration:

- Path separator: `__`
- Array prefix: `@@`

Input JSON:

```json
{
  "sensor": {
    "name": "my sensor",
    "location": { "lat": 46.06, "lon": 11.12 },
    "values": [12, 15, 14]
  },
  "msg_id": "msg_1"
}
```

Flattened output:

```
sensor__name = "my sensor"
sensor__location__lat = 46.06
sensor__location__lon = 11.12
sensor__@@values__0 = 12
sensor__@@values__1 = 15
sensor__@@values__2 = 14
msg_id = "msg_1"
```

---

## JSON Unflattener

### Purpose

- Reconstructs the original nested JSON structure
- Restores arrays, objects, and hierarchy without information loss

### Example

Flattened input:

```
sensor__name = "new sensor"
sensor__location__lat = 46.04
sensor__location__lon = 12.02
sensor__@@values__0 = 22
sensor__@@values__1 = 35
sensor__@@values__2 = 44
msg_id = "msg_3"
```

Unflattened output:

```json
{
  "sensor": {
    "name": "new sensor",
    "location": { "lat": 46.04, "lon": 12.02 },
    "values": [22, 35, 44]
  },
  "msg_id": "msg_3"
}
```

---

## Configuration Parameters

Both processors must use the **same configuration values** to work together correctly.

The JSON Flattener stores its configuration inside the event using the following reserved keys:

```
$sp-dp-json-flattener-level_separator
$sp-dp-json-flattener-prefix_arrays
```

The JSON Unflattener searches for these keys in `Event.getRaw()`.  
If they are not found, it falls back to the values provided in its own configuration. This allows interoperability with external or custom flatteners if required.

### Path Separator

Defines how nested path segments are concatenated.

Default value:

```
__
```

### Array Prefix

Marks array access in flattened paths.

Default value:

```
@@
```

Canonical grammar:

```
@@element__<index>
```

Example paths:

```
@@values__0
@@values__1
@@values__5
```

---

## Path Grammar

| Segment | Meaning |
|--------|--------|
| `@@key` | Array property |
| `<index>` | Explicit array index (integer ≥ 0) |

A path segment represents an array access **if and only if** the key starts with the configured array prefix.

---

## Root and Structural Rules

Within the StreamPipes event model, only JSON objects are valid root elements. The following rules are enforced:

- The root is always a `Map<String, Object>`
- Root‑level path segments must never be array‑annotated
- Arrays may only appear as values of object properties
- Mixed or invalid root types are rejected

These constraints reflect the StreamPipes event model and are enforced symmetrically by both processors.

---

## Node Consistency Rules

Validation is applied per node type:

### Object Node (`{}`)
- ✅ Child access via `key`

### Array Node (`[]`)
- ✅ Parent access via `key@@`
- ✅ Child access via `<index>` (integer ≥ 0)

### Primitive Node
- ❌ Cannot have children

Any violation results in a domain‑specific runtime exception.

---

## Error Handling

All structural and grammar violations raise **domain‑specific unchecked exceptions** (e.g. `PathContextException`) that provide:

- Processing phase (FLATTEN or UNFLATTEN)
- Offending path segment
- Detailed error description

Generic runtime exceptions are intentionally avoided.

---

## Guarantees

This extension guarantees:

- ✅ Lossless flatten / unflatten operations
- ✅ Deterministic behavior
- ✅ Full compatibility with Apache StreamPipes events
- ✅ Strict JSON correctness within the StreamPipes domain
- ✅ Configurable and stable path grammar

---

## Building and Running

### Build the JAR

```bash
mvn clean package -DskipTests
```

Generated artifact:

```
target/sp-dp-json-flattener.jar
```

### Docker Image

```bash
docker build -t json-flattener .
docker run -p 8090:8090 json-flattener
```

A ready‑to‑use `docker-compose.yml` file is provided. Edit the `.env` file to match your environment (for example, when running in the same network as the StreamPipes backend).

Environment variables:

```yaml
SP_CORE_HOST=backend.mydomain.xyz
SP_CORE_PORT=8090
```

### Icon

Icon was created using Gimp, `icon.xcf` file is included in root.

---

## Using the Extension in StreamPipes

1. Start Apache StreamPipes
2. Open the **Extensions** page
3. Ensure the JSON Flattener / Unflattener extension is registered
4. Use the processors in any pipeline

---

## Tests

Unit tests are implemented using JUnit and grouped via **JUnit Tags**:

- **unit** – Feature‑level tests for individual processors
- **roundtrip** – Verifies correctness of `flatten → unflatten` on fixed and randomized structures
- **stress** – Large‑scale randomized stress tests

Randomized tests validate JSON equality using:

```
net.javacrumbs.jsonunit.assertj.JsonAssertions
```

Run all tests:

```bash
mvn test
```

---

## Benchmarks

Benchmarks are implemented using **JMH (Java Microbenchmark Harness)** and support multiple modes:

- AverageTime
- SingleShotTime
- Throughput

### Allocation Profiling

```bash
java -jar target/benchmarks.jar -prof gc
```

Metrics provided include allocation rate and bytes allocated per operation.

### Stack Profiling

```bash
java -jar target/benchmarks.jar -prof stack
```

This reveals recursion depth, hot methods, and call‑tree dominance.

### Real Stack Depth Measurement

Stack depth can be measured by instrumenting the test wrapper and tracking recursion depth using a `ThreadLocal` counter.

---

## Project Structure

```
sp-dp-json-unflattener/
│
├── .env
├── docker-compose
├── icon.xcf
├── pom.xml
├── Dockerfile
├── LICENCE
├── README.md
│
├── src/main/java/org/streampipes/processor/pe/jsonunflattener/│   ├── JsonUnflattenerDataProcessor.java
│   └── Init.java
│
├── src/main/resources/org.streampipes.processor.pe.jsonunflattener/
│   ├── strings.en
│   ├── strings.it
│   ├── documentation.md
│   └── icon.png
│
├── src/test/java/org/streampipes/processor/pe/jsonunflattener/
│   └── JsonUnflattenerUnitTest.java
│
└── src/jmh/java/org/streampipes/processor/pe/jsonunflattener/
    ├── JsonUnflattenerBenchmark.java
    └── JmhRunner.java (main)
```

---

## Development Environment

Developed using:

- Apache Maven 3.9.8
- Java 21 (OpenJDK)
- Linux / WSL2
- Visual Studio Code

Useful IDE extensions:

- Extension Pack for Java
- Debugger for Java

---

## Documentation

Additional documentation is available in the `docs/` directory:

- `Flatten_Unflatten_Contract.md`
- `Flatten_Unflatten_Quick_Reference.md`
- `Flattener_Unflattener_Tests_Implementation.md`

---

## License

This project is distributed under the **Apache License 2.0**.

---

> **This extension bridges hierarchical JSON data with the flat processing model of Apache StreamPipes — without losing structure, semantics, or correctness.**
