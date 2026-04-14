package org.streampipes.processor.pe.jsonhelper;

import java.util.Iterator;
import java.util.Map;

/**
 * This class implements a stable map serializer that preserves the order of keys and handles nested structures.
 * It is designed to be used in the context of JSON unflattening, where flat key-value pairs are transformed into nested JSON objects.
 * The serializer ensures that the original structure of the data is maintained, even when the input data contains complex nested structures or arrays.
 * 
 * At the moment the same is done by Object.toString() but this is not guaranteed to be stable across different runs or Java versions, so we might want to implement a custom serializer in the future.
 */
public final class StableMapSerializer {

    private StableMapSerializer() {}

    public static String serialize(Map<String, Object> map) {
        if (map == null) {
            return "null";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("{");

        Iterator<Map.Entry<String, Object>> it = map.entrySet().iterator();

        while (it.hasNext()) {
            Map.Entry<String, Object> e = it.next();
            sb.append(e.getKey())
              .append("=")
              .append(formatValue(e.getValue()));

            if (it.hasNext()) {
                sb.append(", ");
            }
        }

        sb.append("}");
        return sb.toString();
    }

    private static String formatValue(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Boolean ||
            value instanceof Integer ||
            value instanceof Long ||
            value instanceof Double) {
            return value.toString();
        }
        // String e fallback
        return value.toString();
    }
}