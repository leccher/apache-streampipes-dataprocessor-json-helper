package org.streampipes.processor.pe.jsonhelper.unflattener;

import org.junit.jupiter.api.*;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.streampipes.processor.pe.jsonhelper.JsonUtils;

@Tag("stress")
public class JsonUnflattenerStressTest {

    private final String test_file_path = "test_data";
    
    private static final Logger logger = LoggerFactory.getLogger(JsonUnflattenerStressTest.class);

    @Test
    void stress_random_structures() {

       JsonUnflattenerDataProcessorTestWrapper p = new JsonUnflattenerDataProcessorTestWrapper();
        
        Path directory = Paths.get(test_file_path);

        try (DirectoryStream<Path> stream =
                Files.newDirectoryStream(directory, "flattener_output_*")) {
            int i = 0;
            for (Path file : stream) {
                
                Map<String,Object> data = JsonUtils.parseFileToMap(file);
                logger.info("Processing: {}", data);
                Map<String,Object> out = p.testUnflatten(data);
                logger.info("Output: {}", out);
                JsonUtils.writeMapToJson(test_file_path + "/unflattener_output_" + i++ + ".json", out);
                assertFalse(out.isEmpty());                
            }

        } catch (IOException e) {
            e.printStackTrace();
            return;
        }
    }

}