package com.memorylab.app;

import com.memorylab.experiments.GcWorkloadExperiment;
import com.memorylab.experiments.HeapOomExperiment;
import com.memorylab.experiments.IntegerCachePitfallDemo;
import com.memorylab.experiments.StackDepthExperiment;
import com.memorylab.experiments.StringConcatBenchmark;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Day 10 JVM Memory Lab Orchestrator.
 * Spawns isolated child JVMs with exact -Xss, -Xmx64m, and -Xlog:gc flags
 * and formats all observed results into structured tables.
 */
public class MemoryLabApp {

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].startsWith("--worker=")) {
            String workerMode = args[0].substring("--worker=".length());
            runWorker(workerMode);
            return;
        }

        printHeader();

        runStackOverflowSection();
        runOomSection();
        runStringConcatSection();
        runGcLogSection();
        runIntegerCacheSection();

        System.out.println("====================================================================================");
        System.out.println("   DAY 10 MEMORY LAB COMPLETED                                                      ");
        System.out.println("====================================================================================");
    }

    private static void runWorker(String mode) {
        switch (mode) {
            case "stack" -> {
                StackDepthExperiment.Result res = new StackDepthExperiment().measureDepth();
                System.out.printf("WORKER_STACK|%d|%s%n", res.maxDepth(), res.errorType());
            }
            case "oom" -> {
                HeapOomExperiment.Result res = new HeapOomExperiment().triggerOom();
                System.out.printf("WORKER_OOM|%d|%d|%d|%s%n",
                        res.maxHeapMb(), res.chunksAllocated(), res.allocatedMb(), res.errorMessage());
            }
            case "gc" -> {
                GcWorkloadExperiment.Summary sum = new GcWorkloadExperiment().runAllocationBurst();
                System.out.printf("WORKER_GC|%d|%d|%d%n",
                        sum.batchesCreated(), sum.maxHeapMb(), sum.freeHeapMbAfterGc());
            }
            default -> throw new IllegalArgumentException("Unknown worker mode: " + mode);
        }
    }

    private static void printHeader() {
        System.out.println("====================================================================================");
        System.out.println("   DAY 10: JVM MEMORY LAB (Java " + System.getProperty("java.version") + ")");
        System.out.println("   StackOverflow (-Xss) | OOM (-Xmx64m) | String+= vs StringBuilder | -Xlog:gc | == ");
        System.out.println("====================================================================================\n");
    }

    private static void runStackOverflowSection() throws IOException, InterruptedException {
        System.out.println("[1] STACKOVERFLOWERROR DEPTH WITH DIFFERENT -Xss VALUES");
        System.out.println("+------------+---------------------+--------------------+");
        System.out.println("| -Xss Flag  | Max Recursion Depth | Error Caught       |");
        System.out.println("+------------+---------------------+--------------------+");

        String[] xssFlags = {"-Xss256k", "-Xss512k", "-Xss1m", "-Xss2m"};
        for (String flag : xssFlags) {
            String output = launchChildJvm(List.of(flag), "--worker=stack");
            String line = findPrefixedLine(output, "WORKER_STACK|");
            if (line != null) {
                String[] parts = line.split("\\|", 3);
                System.out.printf("| %-10s | %19s | %-18s |%n", flag, parts[1], parts[2]);
            } else {
                System.out.printf("| %-10s | %19s | %-18s |%n", flag, "N/A", "SpawnFailed");
            }
        }
        System.out.println("+------------+---------------------+--------------------+\n");
    }

    private static void runOomSection() throws IOException, InterruptedException {
        System.out.println("[2] OUTOFMEMORYERROR UNDER -Xmx64m");
        System.out.println("+------------+-------------+-----------------+------------------------------------------+");
        System.out.println("| JVM Flag   | Max Heap MB | Allocated MB    | Error Caught                             |");
        System.out.println("+------------+-------------+-----------------+------------------------------------------+");

        String output = launchChildJvm(List.of("-Xmx64m"), "--worker=oom");
        String line = findPrefixedLine(output, "WORKER_OOM|");
        if (line != null) {
            String[] parts = line.split("\\|", 5);
            System.out.printf("| %-10s | %11s | %15s | %-40s |%n",
                    "-Xmx64m", parts[1], parts[3] + " MB", truncate(parts[4], 40));
        }
        System.out.println("+------------+-------------+-----------------+------------------------------------------+\n");
    }

    private static void runStringConcatSection() {
        System.out.println("[3] STRING += VS STRINGBUILDER TIMING");
        System.out.println("+------------+------------------+--------------------+----------------+--------+");
        System.out.println("| Iterations | String += (ms)   | StringBuilder (ms) | Speedup        | Length |");
        System.out.println("+------------+------------------+--------------------+----------------+--------+");

        StringConcatBenchmark benchmark = new StringConcatBenchmark();
        List<StringConcatBenchmark.BenchmarkRow> rows = benchmark.runSuite(10_000, 25_000, 50_000);
        for (StringConcatBenchmark.BenchmarkRow row : rows) {
            System.out.printf("| %10d | %16.3f | %18.3f | %13.1fx | %6d |%n",
                    row.iterations(), row.stringPlusMs(), row.stringBuilderMs(),
                    row.speedupRatio(), row.outputLength());
        }
        System.out.println("+------------+------------------+--------------------+----------------+--------+\n");
    }

    private static void runGcLogSection() throws IOException, InterruptedException {
        System.out.println("[4] -Xlog:gc OUTPUT (-Xmx64m -Xlog:gc)");
        System.out.println("------------------------------------------------------------------------------------");
        String output = launchChildJvm(List.of("-Xmx64m", "-Xlog:gc"), "--worker=gc");
        List<String> gcLines = new ArrayList<>();
        for (String line : output.split("\\R")) {
            if (line.contains("[gc") || line.startsWith("WORKER_GC|")) {
                if (line.startsWith("WORKER_GC|")) {
                    String[] p = line.split("\\|");
                    System.out.printf("  Workload Summary -> Batches: %s | Max Heap: %s MB | Free After GC: %s MB%n",
                            p[1], p[2], p[3]);
                } else {
                    gcLines.add(line);
                }
            }
        }
        System.out.println("  Captured GC Log Lines (" + gcLines.size() + "):");
        for (String gcLine : gcLines) {
            System.out.println("    " + gcLine);
        }
        System.out.println();
    }

    private static void runIntegerCacheSection() {
        System.out.println("[5] INTEGER CACHE == PITFALL (-128 TO 127)");
        System.out.println("+-------+---------------+--------+-----------+----------------------------------------------+");
        System.out.println("| Value | In Cache?     | a == b | a.equals  | Explanation                                  |");
        System.out.println("+-------+---------------+--------+-----------+----------------------------------------------+");

        IntegerCachePitfallDemo demo = new IntegerCachePitfallDemo();
        for (IntegerCachePitfallDemo.CaseResult c : demo.evaluateSamples()) {
            System.out.printf("| %5d | %-13s | %-6s | %-9s | %-44s |%n",
                    c.value(), c.withinCacheRange(), c.refEquals(), c.valueEquals(), c.explanation());
        }
        System.out.println("+-------+---------------+--------+-----------+----------------------------------------------+\n");
    }

    private static String launchChildJvm(List<String> jvmFlags, String workerArg)
            throws IOException, InterruptedException {
        String javaExe = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        String classpath = System.getProperty("java.class.path");

        List<String> cmd = new ArrayList<>();
        cmd.add(javaExe);
        cmd.addAll(jvmFlags);
        cmd.add("-cp");
        cmd.add(classpath);
        cmd.add(MemoryLabApp.class.getName());
        cmd.add(workerArg);

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);
        Process process = pb.start();
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        process.waitFor();
        return output;
    }

    private static String findPrefixedLine(String output, String prefix) {
        for (String line : output.split("\\R")) {
            if (line.startsWith(prefix)) {
                return line.trim();
            }
        }
        return null;
    }

    private static String truncate(String text, int maxLen) {
        if (text.length() <= maxLen) {
            return text;
        }
        return text.substring(0, maxLen - 3) + "...";
    }
}
