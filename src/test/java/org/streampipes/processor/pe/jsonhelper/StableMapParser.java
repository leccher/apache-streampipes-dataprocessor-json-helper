package org.streampipes.processor.pe.jsonhelper;

import java.util.HashMap;
import java.util.Map;

/** 
 * From String to Map<String, Object> in a deterministic way, to be used in testing when we want to write the output of the flattener to a file and read it back without worrying about the order of the entries.
 */

public final class StableMapParser {

    private StableMapParser() {}

    public static Map<String, Object> parse(String content) {
        Map<String, Object> map = new HashMap<>();

        if (content == null || content.equals("null")) {
            return map;
        }

        content = content.trim();
        if (content.startsWith("{") && content.endsWith("}")) {
            content = content.substring(1, content.length() - 1);
        }

        if (content.isEmpty()) {
            return map;
        }

        String[] entries = content.split(", ");

        for (String entry : entries) {
            String[] parts = entry.split("=", 2);
            if (parts.length != 2) continue;

            map.put(parts[0], parseValue(parts[1]));
        }

        return map;
    }

    private static Object parseValue(String value) {
        if ("null".equals(value)) return null;
        if ("true".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value))
            return Boolean.parseBoolean(value);

        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {}

        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException ignored) {}

        return value;
    }
}