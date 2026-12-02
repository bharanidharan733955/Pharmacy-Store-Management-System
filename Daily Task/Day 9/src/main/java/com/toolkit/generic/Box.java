package com.toolkit.generic;

import java.util.Objects;

/**
 * Upper-bounded generic container restricted to Number subclasses.
 */
public class Box<T extends Number> {

    private T value;

    public Box(T value) {
        if (value == null) {
            throw new IllegalArgumentException("Box value must not be null.");
        }
        this.value = value;
    }

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        if (value == null) {
            throw new IllegalArgumentException("Box value must not be null.");
        }
        this.value = value;
    }

    public double doubleValue() {
        return value.doubleValue();
    }

    public int intValue() {
        return value.intValue();
    }

    public boolean isPositive() {
        return value.doubleValue() > 0.0;
    }

    public boolean isZero() {
        return Double.compare(value.doubleValue(), 0.0) == 0;
    }

    public double add(Box<? extends Number> other) {
        if (other == null) {
            throw new IllegalArgumentException("Other box must not be null.");
        }
        return this.doubleValue() + other.doubleValue();
    }

    public int compareNumeric(Box<? extends Number> other) {
        if (other == null) {
            throw new IllegalArgumentException("Other box must not be null.");
        }
        return Double.compare(this.doubleValue(), other.doubleValue());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Box<?> box = (Box<?>) o;
        return Objects.equals(value, box.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return String.format("Box<%s>[%s]", value.getClass().getSimpleName(), value);
    }
}
