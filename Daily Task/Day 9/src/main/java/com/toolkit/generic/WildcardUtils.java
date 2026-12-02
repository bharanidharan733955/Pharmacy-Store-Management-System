package com.toolkit.generic;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;

/**
 * Wildcard utility methods demonstrating Unbounded (?), Upper-Bounded (? extends T),
 * and Lower-Bounded (? super T) generics following the PECS principle.
 */
public final class WildcardUtils {

    private WildcardUtils() {
    }

    /**
     * Unbounded wildcard (?): accepts a list of any type for read-only formatting.
     */
    public static List<String> formatAll(List<?> items) {
        if (items == null) {
            throw new IllegalArgumentException("Items list must not be null.");
        }
        List<String> formatted = new ArrayList<>(items.size());
        for (Object item : items) {
            formatted.add(String.valueOf(item));
        }
        return formatted;
    }

    /**
     * Upper-bounded wildcard (? extends Number): safely reads from List<Integer>, List<Double>, etc.
     */
    public static double sumNumbers(List<? extends Number> numbers) {
        if (numbers == null) {
            throw new IllegalArgumentException("Numbers list must not be null.");
        }
        double total = 0.0;
        for (Number num : numbers) {
            if (num != null) {
                total += num.doubleValue();
            }
        }
        return total;
    }

    /**
     * Upper-bounded wildcard (? extends Number): computes average or returns 0.0 when empty.
     */
    public static double averageNumbers(List<? extends Number> numbers) {
        if (numbers == null || numbers.isEmpty()) {
            return 0.0;
        }
        return sumNumbers(numbers) / numbers.size();
    }

    /**
     * Lower-bounded wildcard (? super Integer): safely writes Integers into List<Integer>,
     * List<Number>, or List<Object>.
     */
    public static void appendIntegers(List<? super Integer> target, int... values) {
        if (target == null) {
            throw new IllegalArgumentException("Target list must not be null.");
        }
        for (int val : values) {
            target.add(val);
        }
    }

    /**
     * Classic PECS copy: reads from Producer (? extends T) and writes into Consumer (? super T).
     */
    public static <T> int copyMatching(Collection<? extends T> source,
                                         Collection<? super T> destination,
                                         Predicate<? super T> predicate) {
        if (source == null || destination == null || predicate == null) {
            throw new IllegalArgumentException("Source, destination, and predicate must not be null.");
        }
        int copied = 0;
        for (T item : source) {
            if (predicate.test(item)) {
                destination.add(item);
                copied++;
            }
        }
        return copied;
    }
}
