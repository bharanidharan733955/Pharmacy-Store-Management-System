package com.memorylab.experiments;

import java.util.ArrayList;
import java.util.List;

/**
 * Benchmarks O(N^2) String += concatenation against O(N) StringBuilder.append().
 */
public final class StringConcatBenchmark {

    public record BenchmarkRow(int iterations, double stringPlusMs, double stringBuilderMs,
                               double speedupRatio, int outputLength) {
    }

    public List<BenchmarkRow> runSuite(int... iterationCounts) {
        // Warm up JIT briefly before measuring
        concatWithPlus(1_000);
        concatWithBuilder(1_000);

        List<BenchmarkRow> rows = new ArrayList<>();
        for (int n : iterationCounts) {
            rows.add(measure(n));
        }
        return List.copyOf(rows);
    }

    public BenchmarkRow measure(int iterations) {
        if (iterations <= 0) {
            throw new IllegalArgumentException("Iterations must be positive.");
        }

        long t1 = System.nanoTime();
        String plusOut = concatWithPlus(iterations);
        long t2 = System.nanoTime();

        long t3 = System.nanoTime();
        String builderOut = concatWithBuilder(iterations);
        long t4 = System.nanoTime();

        if (!plusOut.equals(builderOut)) {
            throw new IllegalStateException("Benchmark outputs diverged!");
        }

        double plusMs = (t2 - t1) / 1_000_000.0;
        double builderMs = Math.max(0.001, (t4 - t3) / 1_000_000.0);
        double speedup = plusMs / builderMs;

        return new BenchmarkRow(iterations, plusMs, builderMs, speedup, builderOut.length());
    }

    public String concatWithPlus(int iterations) {
        String s = "";
        for (int i = 0; i < iterations; i++) {
            s += "a";
        }
        return s;
    }

    public String concatWithBuilder(int iterations) {
        StringBuilder sb = new StringBuilder(iterations);
        for (int i = 0; i < iterations; i++) {
            sb.append("a");
        }
        return sb.toString();
    }
}
