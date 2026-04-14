package org.streampipes.processor.pe.jsonhelper;

import static net.javacrumbs.jsonunit.assertj.JsonAssertions.assertThatJson;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonUtils {

    private static final Random RAND = new Random(42);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JsonUtils() {
        // Utility class, no instances allowed
    }
    /**
     * Generate a random Map<String,Object> as JSON structure, with the following constraints:
     *
     * @param maxWidth max number of keys for level
     * @param maxDepth max depth
     * @return random JSON structure
     */
    public static Map<String, Object> generateRandomStructure(int maxWidth, int maxDepth) {
        return generateObject(maxWidth, maxDepth);
    }

    private static Map<String, Object> generateObject(int maxWidth, int depth) {
        Map<String, Object> obj = new LinkedHashMap<>();

        int keys = RAND.nextInt(maxWidth) + 1;

        for (int i = 0; i < keys; i++) {
            obj.put(generateRandomString(1, 10), generateValue(maxWidth, depth - 1));
        }

        return obj;
    }

    private static Object generateValue(int maxWidth, int depth) {
        if (depth <= 0) {
            return generateRandomValue();
        }
        int choice = RAND.nextInt(3);
        return switch (choice) {
            case 0 -> generateObject(maxWidth, depth); // nested object
            case 1 -> generateArray(maxWidth, depth); // array as value
            default -> generateRandomValue(); // primitive
        };
    }

    private static List<Object> generateArray(int maxWidth, int depth) {
        List<Object> list = new ArrayList<>();
        int len = RAND.nextInt(maxWidth) + 1;
        for (int i = 0; i < len; i++) {
            list.add(generateValue(maxWidth, depth - 1));
        }
        return list;
    }

    private static Object generateRandomValue() {
        int choose = RAND.nextInt(5);
        return switch (choose) {
            case 0 -> RAND.nextInt(10_000);
            case 1 -> generateRandomString(1,20);
            case 2 -> RAND.nextBoolean();
            case 3 -> null;
            default -> RAND.nextDouble();
        };
    }

    private static String generateRandomString(int minLength, int maxLength) {
        String FIRST_CHARS =
            "abcdefghijklmnopqrstuvwxyz" +
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ" +
            "_";
        // others
        String OTHER_CHARS =
            "abcdefghijklmnopqrstuvwxyz" +
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ" +
            "0123456789" +
            "_@@àèìòùÀÈÌÒÙ" +
            "-.^()!£$&/=?^,§*[€|!<>";
        if (minLength < 1 || maxLength < minLength) {
            throw new IllegalArgumentException("Invalid key length bounds");
        }

        int length = minLength + RAND.nextInt(maxLength - minLength + 1);

        StringBuilder sb = new StringBuilder(length);

        // Primo carattere
        sb.append(FIRST_CHARS.charAt(
                RAND.nextInt(FIRST_CHARS.length())
        ));

        // Caratteri successivi
        for (int i = 1; i < length; i++) {
            sb.append(OTHER_CHARS.charAt(
                    RAND.nextInt(OTHER_CHARS.length())
            ));
        }

        return sb.toString();
    }

    /**
     * Given a nested structure (Map/List) and a path of keys/indices, navigate the structure and return the element at the end of the path.
     * @param current
     * @param path
     * @return
     */
    @SuppressWarnings("unchecked")
    public static Object getElementNested(Object current, Object... path) {

        for (Object step : path) {

            if (current == null) {
                throw new AssertionError("Encountered null while navigating path");
            }

            if (step instanceof String key) {
                if (!(current instanceof Map<?, ?> map)) {
                    throw new AssertionError(
                        "Expected Map but got " + current.getClass()
                    );
                }
                current = ((Map<String, Object>) map).get(key);

            } else if (step instanceof Integer index) {
                if (!(current instanceof List<?> list)) {
                    throw new AssertionError(
                        "Expected List but got " + current.getClass()
                    );
                }
                if (index < 0 || index >= list.size()) {
                    throw new AssertionError(
                        "Index " + index + " out of bounds for list of size " + list.size()
                    );
                }
                current = list.get(index);

            } else {
                throw new IllegalArgumentException(
                    "Path element must be String (map key) or Integer (list index)"
                );
            }
        }

        return current;
    }

    /**
     * From an embedded element structure build the corresponding flattened key, using the provided separator and array postfix.
     * @param root
     * @param level_separator
     * @param suffix_arrays
     * @param path
     * @return the object contained inside the flattened structure at the given path
     */
    public static String getPathFlatten(
        Map<String, Object> root,
        String level_separator,
        String suffix_arrays,
        Object... path
    ) {

        if (path == null || path.length == 0) {
            throw new IllegalArgumentException("Path cannot be null or empty");
        }

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < path.length; i++) {
            Object element = path[i];

            if (element instanceof String s) {
                if (i > 0) {
                    sb.append(level_separator);
                }
                sb.append(s);
            }
            else if (element instanceof Integer idx) {
                if (idx < 0) {
                    throw new IllegalArgumentException(
                        "Array index must be non-negative: " + idx
                    );
                }
                sb.append(suffix_arrays);
                 if (i > 0) {
                    sb.append(level_separator);
                }
                sb.append(idx);
            }
            else {
                throw new IllegalArgumentException(
                    "Path elements must be String or Integer, found: "
                    + element.getClass().getSimpleName()
                );
            }
        }

        return sb.toString();
    }

    /**
     * Given a flattened structure and a path of keys/indices, build the corresponding flattened key and return the element at the end of the path.
     * @param root
     * @param separator
     * @param arrayPostfix
     * @param path
     * @return
     */
    public static Object getElementFlatten(
            Map<String, Object> root,
            String separator,
            String arrayPostfix,
            Object... path
    ) {

        if (root == null) {
            throw new IllegalArgumentException("Root structure is null");
        }
        String flat_key = getPathFlatten(root, separator, arrayPostfix, path);

        Object current = root.get(flat_key);

        return current;
    }

    /**
     * Useful to get a readable string representation of a JSON structure for debugging purposes.
     * @param obj
     * @return
     */
    public static String toJsonString(Object obj) {
        try {
            return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
        } catch (Exception e) {
            return String.valueOf(obj);
        }
    }

    @SuppressWarnings("unchecked")
    public static String toMapString(Object obj) {
        if (obj instanceof Map<?, ?> map) {
            return StableMapSerializer.serialize((Map<String, Object>) map);
        }
        return String.valueOf(obj);
    }

    /**
     * Wrapper around assertThatJson to provide a more informative error message in case of failure, showing the JSON structures in a pretty-printed format.
     * @param first
     * @param second
     */
    public static void assertEqualsJson(Object first, Object second) {
        try {
            assertThatJson(first).isEqualTo(second);
        } catch (AssertionError e) {
            String firstStr = toJsonString(first);
            String secondStr = toJsonString(second);
            String message = "JSON differ:\nFirst:\n" + firstStr + "\nSecond:\n" + secondStr;
            throw new AssertionError(message, e);
        }
    }

    public static void writeMapToJson(String filename, Map<String, Object> map)
            throws IOException {

        MAPPER.writeValue(new File(filename), map);
    }

    public static void writeMapToFile(String filename, Map<String, Object> map)
            throws IOException {

        MAPPER.writeValue(new File(filename), map);
    }
    
    @SuppressWarnings("unchecked")
    public static Map<String, Object> parseFileToJson(String filename)
            throws IOException {

        return MAPPER.readValue(
            new File(filename),
            Map.class
        );
    }
    
    public static Map<String, Object> parseFileToMap(Path file) throws IOException {
        return StableMapParser.parse(Files.readString(file).trim());
    }
}
