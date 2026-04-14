package org.streampipes.processor.pe.jsonhelper.flattener;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.streampipes.processor.pe.jsonhelper.JsonUtils;

@Tag("unit")
@Tag("flattener")
class JsonFlattenerUnitTest {
    private static final Logger logger = LoggerFactory.getLogger(JsonFlattenerUnitTest.class);

    private JsonFlattenerDataProcessorTestWrapper f;

    // Just used to make all more readable
    private Object read(Map<String,Object> out,Object ... path) {
        return JsonUtils.getElementFlatten(out, f.getLevel_separator(), f.getSuffix_arrays(), path);
    }

    @BeforeEach
    void setup() {
        f = new JsonFlattenerDataProcessorTestWrapper();
        f.setLevel_separator("__");
        f.setSuffix_arrays("@@");
    }

    @Test
    @Tag("simpleobject")
    void flattenSimpleObject() {
        Map<String,Object> input = Map.of(
            "robot", Map.of("speed", 3.4)
        );
        logger.info("Input: {}", JsonUtils.toJsonString(input));
        Map<String,Object> flat = new LinkedHashMap<>();
        f.testFlatten("", input, flat);
        logger.info("Output: {}", JsonUtils.toMapString(flat));
        
        assertEquals(3.4, flat.get("robot__speed"));
        assertEquals(3.4, read(flat, "robot", "speed"));
    }

    @Test
    @Tag("simplearray")
    void flattenSimpleArray() {
        Map<String,Object> input = Map.of(
            "arr", List.of(10, true, "x")
        );

        logger.info("Input: {}", JsonUtils.toJsonString(input));
        Map<String,Object> flat = new LinkedHashMap<>();
        f.testFlatten("", input, flat);
        logger.info("Output: {}", JsonUtils.toMapString(flat));

        assertEquals(10, flat.get("arr@@__0"));
        assertEquals(true, flat.get("arr@@__1"));
        assertEquals("x", flat.get("arr@@__2"));
        assertEquals(10, read(flat, "arr", 0));
        assertEquals(true, read(flat, "arr", 1));
        assertEquals("x", read(flat, "arr", 2));
    }

    @Test
    @Tag("arrayofobjects")
    void flattenArrayOfObjects() {
        Map<String,Object> input = Map.of(
            "arr", List.of(
                Map.of("a", 1),
                Map.of("b", 2)
            )
        );

        logger.info("Input: {}", JsonUtils.toJsonString(input));
        Map<String,Object> flat = new LinkedHashMap<>();
        f.testFlatten("", input, flat);
        logger.info("Output: {}", JsonUtils.toMapString(flat));
        
        assertEquals(1, flat.get("arr@@__0__a"));
        assertEquals(2, flat.get("arr@@__1__b"));
        assertEquals(1, read(flat, "arr", 0, "a"));
        assertEquals(2, read(flat, "arr", 1, "b"));
    }

    @Test
    @Tag("nestedstructure")
    void flattenNestedStructure() {
        Map<String,Object> input = Map.of(
            "root", Map.of(
                "arr", List.of(1, 2),
                "obj", Map.of("x", true)
            )
        );
        logger.info("Input: {}", JsonUtils.toJsonString(input));
        Map<String,Object> flat = new LinkedHashMap<>();
        f.testFlatten("", input, flat);
        logger.info("Output: {}", JsonUtils.toMapString(flat));
        
        assertEquals(1, flat.get("root__arr@@__0"));
        assertEquals(2, flat.get("root__arr@@__1"));
        assertEquals(true, flat.get("root__obj__x"));
        assertEquals(1, read(flat, "root", "arr", 0));
        assertEquals(2, read(flat, "root", "arr", 1));
        assertEquals(true, read(flat, "root", "obj", "x"));
    }

    @Test
    @Tag("more1stlevelstructure")
    void flattenMore1stLevelStructure() {
        Map<String,Object> input = Map.of(
            "arr1", List.of(1, 2),
            "arr2", List.of(3, 4),
            "arr", Map.of("a", List.of("b", "c"))
        );
        logger.info("Input: {}", JsonUtils.toJsonString(input));
        Map<String,Object> flat = new LinkedHashMap<>();
        f.testFlatten("", input, flat);
        logger.info("Output: {}", JsonUtils.toMapString(flat));

        assertEquals(1, flat.get("arr1@@__0"));
        assertEquals(2, flat.get("arr1@@__1"));
        assertEquals(3, flat.get("arr2@@__0"));
        assertEquals(4, flat.get("arr2@@__1"));
        assertEquals("b", flat.get("arr__a@@__0"));
        assertEquals("c", flat.get("arr__a@@__1"));
        
        
        assertEquals(1, read(flat, "arr1",0));
        assertEquals(2, read(flat, "arr1",1));
        assertEquals(3, read(flat, "arr2",0));
        assertEquals(4, read(flat, "arr2",1));
        assertEquals("b", read(flat, "arr", "a", 0));
        assertEquals("c", read(flat, "arr", "a", 1));
        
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
    void flattenWithDifferentSeparators(String levelSeparator,String suffixArrays) {
        logger.info("Test for flatting using level separator '{}' and array suffix '{}'", levelSeparator, suffixArrays);
        f.setLevel_separator(levelSeparator);
        f.setSuffix_arrays(suffixArrays);

        Map<String,Object> input = Map.of(
            "root",Map.of(
                "arr1", List.of(1, 2),
                "arr2", List.of(3, 4),
                "arr", Map.of("a", List.of("b", "c"))
            )
        );

        logger.info("Input: {}", JsonUtils.toJsonString(input));
        Map<String,Object> flat = new LinkedHashMap<>();
        f.testFlatten("", input, flat);
        logger.info("Output: {}", JsonUtils.toMapString(flat));
        
        assertEquals(1, read(flat, "root","arr1", 0));
        assertEquals(2, read(flat, "root","arr1", 1));
        assertEquals(3, read(flat, "root","arr2", 0));
        assertEquals(4, read(flat, "root","arr2", 1));
        assertEquals("b", read(flat, "root","arr", "a", 0));
        assertEquals("c", read(flat, "root","arr", "a", 1));
    }

}