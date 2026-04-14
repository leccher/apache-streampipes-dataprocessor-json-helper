# JSON Flattener

The **JSON Flattener** processor transforms any nested JSON structure into a flat list of fields, following a user-defined set of rules.

<p align="center"> 
    <img src="icon.png" width="150px;" class="pe-image-documentation"/>
</p>

## ✔️ Features

- **Custom key separator** (default `"__"`)
- **Optional array flattening**
- **Depth limit** to avoid excessive flattening
- **Field exclusion** via comma-separated list
- **Preserves numeric and boolean types**
- Produces a well‑structured event ideal for:
  - dashboards  
  - machine learning  
  - data warehouses  
  - time-series storage  

## 📥 Example Input

```json
{
  "robot": {
    "info": { "speed": 3.4, "torque": 7.8 },
    "state": "busy"
  },
  "camera": { "quality": 0.92 }
}
```

## 📤 Example Output

```json
{
  "robot__info__speed": 3.4,
  "robot__info__torque": 7.8,
  "robot__state": "busy",
  "camera__quality": 0.92
}
```

## ⚙️ Configuration Parameters

**Separator**: Specifies the string used to join key fragments (e.g., "__", ".", "-").

**Flatten arrays**:
- **true**: items[0].speed → items__0__speed
- **false**: arrays remain as lists

**Maximum depth**: Limits recursion depth. Set to 0 for unlimited flattening.

**Excluded fields**: 
Example: robot__info__torque, camera__quality
These fields will be skipped in the output.

## 📝 Notes

The schema is dynamic and adapts at runtime.
Output values preserve numeric and boolean types.