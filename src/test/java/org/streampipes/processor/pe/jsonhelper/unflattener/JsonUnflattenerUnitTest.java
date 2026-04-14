package org.streampipes.processor.pe.jsonhelper.unflattener;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.streampipes.processor.pe.jsonhelper.JsonUtils;

import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@Tag("unit")
@Tag("unflattener")
class JsonUnflattenerUnitTest {

    private static final Logger logger = LoggerFactory.getLogger(JsonUnflattenerUnitTest.class);

    private JsonUnflattenerDataProcessorTestWrapper u;

    // Just to make all more readable
    private Object read(Map<String,Object> flat, Object ... path) {
        return JsonUtils.getElementNested(flat, path);
    }


    @BeforeEach
    void setup() {
        u = new JsonUnflattenerDataProcessorTestWrapper();
        u.setLevel_separator("__");
        u.setSuffix_arrays("@@");
    }

    @Test
    void unflattenSimpleArray() {
        Map<String,Object> flat = Map.of(
            "arr@@__0", 10,
            "arr@@__1", true,
            "arr@@__2", "x"
        );

        logger.info("Input flat map: {}", JsonUtils.toMapString(flat));
        Map<String,Object> nested = u.testUnflatten(flat);
        logger.info("Output nested map: {}", JsonUtils.toJsonString(nested));
        List<?> arr = (List<?>) nested.get("arr");

        assertEquals(List.of(10, true, "x"), arr);
        assertEquals(List.of(10, true, "x"), read(nested, "arr"));
    }

    @Test
    void unflattenArrayOfObjects() {
        Map<String,Object> flat = Map.of(
            "arr@@__0__a", 1,
            "arr@@__1__b", 2
        );
        logger.info("Input flat map: {}", JsonUtils.toMapString(flat));
        Map<String,Object> nested = u.testUnflatten(flat);
        logger.info("Output nested map: {}", JsonUtils.toJsonString(nested));
        List<?> arr = (List<?>) nested.get("arr");

        assertEquals(1, ((Map<?,?>) arr.get(0)).get("a"));
        assertEquals(2, ((Map<?,?>) arr.get(1)).get("b"));
        assertEquals(1, read(nested, "arr", 0, "a"));
        assertEquals(2, read(nested, "arr", 1, "b"));
    }

    @Tag("parameters")
    @ParameterizedTest
    // Just 1 value @ValueSource(strings = {"__", "..", "/", "::"})
    @CsvSource({
        "__,@@",
        "..,##",
        "/,@#",
        "::,#@",
        "__,[arr]",
        ".,(arr)",
        "/,-arr-",
        "::,-arr-"
    })
    void unflattenNestedStructure(String levelSeparator, String suffixArrays) {
        logger.info("Test for unflatting using level separator '{}' and array suffix '{}'", levelSeparator, suffixArrays);
        u.setLevel_separator(levelSeparator);
        u.setSuffix_arrays(suffixArrays);
        Map<String,Object> flat = Map.of(
            "root" + levelSeparator + "arr" + suffixArrays + levelSeparator + "0", 1,
            "root" + levelSeparator + "arr" + suffixArrays + levelSeparator + "1", 2,
            "root" + levelSeparator + "ele_array" + suffixArrays + levelSeparator + "0" + levelSeparator + "property1", "x",
            "root" + levelSeparator + "ele_array" + suffixArrays + levelSeparator + "1" + levelSeparator + "property2", "y",
            "root" + levelSeparator + "ele_array" + suffixArrays + levelSeparator + "2" + levelSeparator + "property3" + levelSeparator + "field", "f",
            "root" + levelSeparator + "ele_array" + suffixArrays + levelSeparator + "2" + levelSeparator + "property3" + levelSeparator + "fields" + suffixArrays + levelSeparator + "0", "a",
            "root" + levelSeparator + "ele_array" + suffixArrays + levelSeparator + "2" + levelSeparator + "property3" + levelSeparator + "fields" + suffixArrays + levelSeparator + "1", "b",
            "root" + levelSeparator + "obj" + levelSeparator + "x", true
        );

        logger.info("Input flat map: {}", JsonUtils.toMapString(flat));
        Map<String,Object> nested = u.testUnflatten(flat);
        logger.info("Output nested map: {}", JsonUtils.toJsonString(nested));

        assertEquals(List.of(1,2), read(nested, "root", "arr"));
        assertEquals(true, read(nested, "root", "obj", "x"));
        assertEquals("x", read(nested, "root", "ele_array", 0, "property1"));
        assertEquals("y", read(nested, "root", "ele_array", 1, "property2"));
        assertEquals("f", read(nested, "root", "ele_array", 2, "property3", "field"));
        assertEquals("a", read(nested, "root", "ele_array", 2, "property3", "fields", 0));
        assertEquals("b", read(nested, "root", "ele_array", 2, "property3", "fields", 1));
    }   

}