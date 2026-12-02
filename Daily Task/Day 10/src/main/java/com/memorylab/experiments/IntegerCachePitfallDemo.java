package com.memorylab.experiments;

import java.util.ArrayList;
import java.util.List;

/**
 * Demonstrates the IntegerCache [-128, 127] == identity pitfall vs .equals().
 */
public final class IntegerCachePitfallDemo {

    public record CaseResult(int value, boolean withinCacheRange, boolean refEquals,
                             boolean valueEquals, String explanation) {
    }

    public List<CaseResult> evaluateSamples() {
        int[] testValues = {-129, -128, 0, 127, 128, 1000};
        List<CaseResult> results = new ArrayList<>(testValues.length);

        for (int val : testValues) {
            Integer a = Integer.valueOf(val);
            Integer b = Integer.valueOf(val);
            boolean cached = val >= -128 && val <= 127;
            boolean sameRef = (a == b);
            boolean sameVal = a.equals(b);
            String note = cached
                    ? "Cached singleton in IntegerCache [-128..127]"
                    : "Outside cache: distinct heap objects allocated";
            results.add(new CaseResult(val, cached, sameRef, sameVal, note));
        }
        return List.copyOf(results);
    }
}
