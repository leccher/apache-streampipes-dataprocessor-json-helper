package org.streampipes.processor.pe.jsonhelper.benchmark;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.streampipes.processor.pe.jsonhelper.flattener.JsonFlattenerDataProcessorTestWrapper;
import org.streampipes.processor.pe.jsonhelper.unflattener.JsonUnflattenerDataProcessorTestWrapper;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 10, time = 1)
@Fork(1)
@State(Scope.Benchmark)
public class JsonFlattenerBenchmark {

    private String test_file_path = "benchmark_test_files";
    private JsonFlattenerDataProcessorTestWrapper fdpw;
    private JsonUnflattenerDataProcessorTestWrapper ufpw;
    private Object structure;

    /**
     * Parametri del benchmark
     * Puoi aumentarli per stress test
     */
    @Param({"3", "5", "7"})
    private int depth;

    @Param({"3", "5", "7"})
    private int width;

    @Setup(Level.Trial)
    public void setup() {
        fdpw = new JsonFlattenerDataProcessorTestWrapper();
        ufpw = new JsonUnflattenerDataProcessorTestWrapper();
        structure = JsonUtils.generateRandomStructure(depth, width);
        Path dir = Paths.get(test_file_path);

        // delete test directory and its contents if it exists

        try {
            if (Files.exists(dir)) {
                Files.delete(dir);
            }
            Files.createDirectories(dir);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Benchmark
    public void benchmarkFlatten(Blackhole blackhole) {
        Map<String, Object> out = new LinkedHashMap<>();
        fdpw.testFlatten("", structure, out);
        Object rebuild =ufpw.testUnflatten(out);
        // Evita dead-code elimination
        blackhole.consume(rebuild);
    }


}