# JSON Flattener — StreamPipes Processor

>NB: This extensions i complementary to **JSONUnflattener**.

The **JSON Flattener** is a custom processor for Apache StreamPipes that transforms nested JSON structures into a flat set of key–value pairs.
After needed manipulation, flatten JSON can rebuilded at original struture using **JSON Unflattener** data processor.
This greatly simplifies downstream processing, dashboarding, ML pipelines, and storage in time-series or relational databases.

---

## 🚀 Features

- Fully recursive JSON flattening  
- Customizable key separator (`__`, `.`, `_`, `-`, etc.)  
- Optional array flattening  
- Depth limiting to prevent excessive flattening  
- Field exclusion using a comma-separated list  
- Numeric and boolean values retain their native types  
- Dynamic output schema (auto-detected at runtime)  
- Compatible with current develpoping version StreamPipes **0.99.0**

---

## 📦 Example

### Input JSON

``` json
{
  "robot__info__speed": 3.4,
  "robot__info__torque": 7.8,
  "robot__state": "busy",
  "robot__@@speed_mode__0": "slow",
  "robot__@@speed_mode__1": "normal",
  "robot__@@speed_mode__2": "fast",
  "camera__quality": 0.92,
  "states__@@mode__0":"free",
  "states__@@mode__1":"bosy"
}
```

### Flattened Output

``` json
{
  "robot": {
    "info": { "speed": 3.4, "torque": 7.8 },
    "state": "busy",
    "speed_mode":["slow","normal","fast"]
  },
  "camera": {
    "quality": 0.92
  },
  "states":{
    "mode":["free","busy"]
  }
}
```

---

## Overview

Apache StreamPipes processes events as flat key–value structures:

```
Map<String, Object>
```

While this model is highly efficient for stream processing, many real-world data
sources emit **nested JSON objects and arrays**. This extension provides two
complementary processors that enable **lossless round‑trip transformation**
between nested JSON structures and flat StreamPipes events.

**Core invariant**:

```
unflatten(flatten(x)) ≡ x
```

---

## Why This Extension Exists

StreamPipes events always expose data via:

```
Event.getRaw() → Map<String, Object>
```

This model imposes the following constraints:

- The root element must always be a JSON object
- All keys must be strings
- Arrays can only appear as values (never as the root)

However, many sensors, APIs, and connectors naturally emit nested JSON, such as:

```json
{
  "sensor": {
    "location": { "lat": 46.06, "lon": 11.12 },
    "values": [12, 15, 14]
  }
}
```

Without a deterministic mapping:

- nested fields are difficult to address
- array elements cannot be referenced uniformly
- structural information is often lost

This extension solves the problem by defining a **strict, reversible grammar**
for flattening and unflattening JSON data within the StreamPipes event model.

---

## Components

### JSON Flattener

**Purpose**

- Converts nested JSON objects and arrays into a flat map
- Exposes all values as first‑class StreamPipes fields
- Uses configurable path separators and array markers

**Example**

Configuration:

- Path separator: `__`
- Array prefix: `@@`

Input:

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

### JSON Unflattener

**Purpose**

- Reconstructs the original nested JSON structure
- Restores object hierarchy and arrays without information loss

**Example**

Input:

```
sensor__name = "new sensor"
sensor__location__lat = 46.04
sensor__location__lon = 12.02
sensor__@@values__0 = 22
sensor__@@values__1 = 35
sensor__@@values__2 = 44
msg_id = "msg_3"
```

Output:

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

Both processors must use **the same configuration** in order to work together.

The JSON Flattener stores its configuration inside the event using the following
special keys:

```
$sp-dp-json-flattener-level_separator
$sp-dp-json-flattener-prefix_arrays
```

The JSON Unflattener looks for these keys in `Event.getRaw()`.  
If they are not present, it falls back to the values provided in its own
configuration, allowing interoperability with other flattening mechanisms if
necessary.

### Path Separator

Defines how nested path segments are concatenated.

Default value:

```
__
```

---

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

Examples:

```
@@values__0
@@values__1
@@values__5
```

---

## Structural Rules

The following structural constraints are enforced symmetrically by both
processors:

- The root element must be a JSON object (`Map<String, Object>`)
- Arrays cannot appear at the root level
- Arrays may only appear as values of object properties
- Primitive values cannot have children

Any violation results in a domain‑specific runtime exception.

---

## Building and Running

### Build the JAR

```bash
mvn clean package -DskipTests
```

### Docker

```bash
docker build -t json-flattener .
docker run -p 8090:8090 json-flattener
```

A `docker-compose.yml` file and a `.env` file are provided for convenient local
deployment.

---

## Tests

JUnit tests are grouped using **JUnit Tags**:

- **unit** – feature-level tests for individual processors
- **roundtrip** – verifies `flatten → unflatten` correctness
- **stress** – randomized structure stress tests

Run tests with:

```bash
mvn test
```

---

## Benchmarking

Performance benchmarks are implemented using **JMH (Java Microbenchmark Harness)**.

Supported benchmark modes include:

- `AverageTime`
- `Throughput`
- Allocation profiling (`gc`)
- Stack profiling (`stack`)

Example:

```bash
java -jar target/benchmarks.jar -prof gc -prof stack
```

---

## Project Structure

```
json-flattener/
├── src/main/java
├── src/test/java
├── src/jmh/java
├── docker-compose.yml
├── Dockerfile
├── pom.xml
└── README.md
```

---

## License

This project is distributed under the **Apache License 2.0**.

---

> **This extension bridges hierarchical JSON data with the flat processing model
of Apache StreamPipes — without losing structure, semantics, or correctness.**
