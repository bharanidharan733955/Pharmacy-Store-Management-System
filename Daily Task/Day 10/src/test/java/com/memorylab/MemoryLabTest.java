package com.memorylab;

import com.memorylab.experiments.IntegerCachePitfallDemo;
import com.memorylab.experiments.StackDepthExperiment;
import com.memorylab.experiments.StringConcatBenchmark;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 10 - JVM Memory Lab Unit Tests")
public class MemoryLabTest {

    @Nested
    @DisplayName("1. StackOverflowError Depth Tests")
    class StackTests {

        @Test
        @DisplayName("1a. StackDepthExperiment catches StackOverflowError with positive recursion depth")
        void testStackDepthMeasurement() {
            StackDepthExperiment exp = new StackDepthExperiment();
            StackDepthExperiment.Result res = exp.measureDepth();

            assertTrue(res.maxDepth() > 100, "Stack depth should exceed 100 frames");
            assertEquals("StackOverflowError", res.errorType());
        }

        @Test
        @DisplayName("1b. Larger -Xss stack size permits deeper recursion than smaller -Xss")
        void testLargerXssIncreasesDepth() throws Exception {
            int depth256k = runStackWorker("-Xss256k");
            int depth1m = runStackWorker("-Xss1m");

            assertTrue(depth1m > depth256k,
                    () -> String.format("Expected -Xss1m (%d) > -Xss256k (%d)", depth1m, depth256k));
        }

        private int runStackWorker(String xssFlag) throws Exception {
            String javaExe = Path.of(System.getProperty("java.home"), "bin", "java").toString();
            String cp = System.getProperty("java.class.path");
            Process process = new ProcessBuilder(
                    javaExe, xssFlag, "-cp", cp, "com.memorylab.app.MemoryLabApp", "--worker=stack")
                    .redirectErrorStream(true)
                    .start();
            String out = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            assertEquals(0, process.waitFor());
            for (String line : out.split("\\R")) {
                if (line.startsWith("WORKER_STACK|")) {
                    return Integer.parseInt(line.split("\\|")[1]);
                }
            }
            fail("Missing WORKER_STACK output: " + out);
            return -1;
        }
    }

    @Nested
    @DisplayName("2. OutOfMemoryError (-Xmx64m) & -Xlog:gc Tests")
    class HeapAndGcTests {

        @Test
        @DisplayName("2a. Child JVM with -Xmx64m reproduces and catches OutOfMemoryError")
        void testOomUnderXmx64m() throws Exception {
            String javaExe = Path.of(System.getProperty("java.home"), "bin", "java").toString();
            String cp = System.getProperty("java.class.path");
            Process process = new ProcessBuilder(
                    javaExe, "-Xmx64m", "-cp", cp, "com.memorylab.app.MemoryLabApp", "--worker=oom")
                    .redirectErrorStream(true)
                    .start();
            String out = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            assertEquals(0, process.waitFor());
            assertTrue(out.contains("WORKER_OOM|64|"), "Expected 64 MB max heap in: " + out);
            assertTrue(out.contains("OutOfMemoryError"), "Expected OutOfMemoryError in: " + out);
        }

        @Test
        @DisplayName("2b. Child JVM with -Xmx64m -Xlog:gc emits GC log lines")
        void testGcLogOutput() throws Exception {
            String javaExe = Path.of(System.getProperty("java.home"), "bin", "java").toString();
            String cp = System.getProperty("java.class.path");
            Process process = new ProcessBuilder(
                    javaExe, "-Xmx64m", "-Xlog:gc", "-cp", cp, "com.memorylab.app.MemoryLabApp", "--worker=gc")
                    .redirectErrorStream(true)
                    .start();
            String out = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            assertEquals(0, process.waitFor());
            assertTrue(out.contains("[gc"), "Expected unified GC log lines in: " + out);
            assertTrue(out.contains("WORKER_GC|"), "Expected WORKER_GC summary in: " + out);
        }
    }

    @Nested
    @DisplayName("3. String += vs StringBuilder Tests")
    class StringBenchmarkTests {

        @Test
        @DisplayName("3a. StringBuilder produces identical output and runs significantly faster than String +=")
        void testStringBuilderFasterThanPlus() {
            StringConcatBenchmark benchmark = new StringConcatBenchmark();
            List<StringConcatBenchmark.BenchmarkRow> rows = benchmark.runSuite(10_000);
            StringConcatBenchmark.BenchmarkRow row = rows.get(0);

            assertEquals(10_000, row.outputLength());
            assertTrue(row.stringBuilderMs() < row.stringPlusMs(),
                    "StringBuilder should be faster than String += for 10,000 concats");
        }
    }

    @Nested
    @DisplayName("4. Integer Cache == Pitfall Tests")
    class IntegerCacheTests {

        @Test
        @DisplayName("4a. Cached range [-128..127] satisfies == while values outside fail == but pass equals()")
        void testIntegerCacheBoundaries() {
            IntegerCachePitfallDemo demo = new IntegerCachePitfallDemo();
            List<IntegerCachePitfallDemo.CaseResult> cases = demo.evaluateSamples();

            for (IntegerCachePitfallDemo.CaseResult c : cases) {
                assertTrue(c.valueEquals(), "equals() must always be true for equal numeric values");
                assertEquals(c.withinCacheRange(), c.refEquals(),
                        "Reference equality == must match [-128..127] cache membership for value " + c.value());
            }
        }
    }
}
