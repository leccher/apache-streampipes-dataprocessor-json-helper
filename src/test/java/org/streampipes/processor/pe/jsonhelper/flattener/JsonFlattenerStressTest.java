package org.streampipes.processor.pe.jsonhelper.flattener;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.streampipes.processor.pe.jsonhelper.JsonUtils;

@Tag("stress")
public class JsonFlattenerStressTest {
    private final String test_file_path = "test_data";
    
    private static final Logger logger = LoggerFactory.getLogger(JsonFlattenerStressTest.class);

    private JsonFlattenerDataProcessorTestWrapper dpw;

    @Test
    void stress_50_random_structures() throws IOException {
        dpw = new JsonFlattenerDataProcessorTestWrapper();
        stress_random_structures( 50);
    }

    @SuppressWarnings("unchecked")
    public void stress_random_structures(int iterations) throws IOException {
        
        Path dir = Paths.get(test_file_path);

        try {
            if (Files.notExists(dir)) {
                Files.createDirectories(dir);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        for (int i=0; i<iterations; i++) {

            Object json = JsonUtils.generateRandomStructure(6, 6);
            logger.info("Input JSON: {}", JsonUtils.toJsonString(json));
            JsonUtils.writeMapToJson(test_file_path + "/flattener_input_" + i + ".json", (Map<String, Object>) json);
            Map<String,Object> flat = new LinkedHashMap<>();
            dpw.testFlatten("", json, flat);
            logger.info("Output: {}", JsonUtils.toMapString(flat));
            JsonUtils.writeMapToFile(test_file_path + "/flattener_output_" + i + ".txt", flat);

            assertFalse(flat.isEmpty());
        }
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
    void flattenWithDifferentSeparators(String levelSeparator,String suffixArrays) throws IOException {
        logger.info("Test for flatting using level separator '{}' and array suffix '{}'", levelSeparator, suffixArrays);
        dpw = new JsonFlattenerDataProcessorTestWrapper();
        dpw.setLevel_separator(levelSeparator);
        dpw.setSuffix_arrays(suffixArrays);
        stress_random_structures(20);
    }
}