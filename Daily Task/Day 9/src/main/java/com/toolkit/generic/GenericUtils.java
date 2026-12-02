package com.toolkit.generic;

import java.util.Collection;
import java.util.Iterator;

public final class GenericUtils {

    private GenericUtils() {
    }

    public static <T extends Comparable<T>> T max(T first, T second) {
        if (first == null || second == null) {
            throw new IllegalArgumentException("Arguments to max() must not be null.");
        }
        return first.compareTo(second) >= 0 ? first : second;
    }

    public static <T extends Comparable<T>> T max(Collection<T> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Collection passed to max() must not be null or empty.");
        }
        Iterator<T> iterator = items.iterator();
        T currentMax = iterator.next();
        if (currentMax == null) {
            throw new IllegalArgumentException("Collection elements must not be null.");
        }
        while (iterator.hasNext()) {
            T candidate = iterator.next();
            if (candidate == null) {
                throw new IllegalArgumentException("Collection elements must not be null.");
            }
            if (candidate.compareTo(currentMax) > 0) {
                currentMax = candidate;
            }
        }
        return currentMax;
    }
}
