package com.shapeinvoice.model;

public record Triangle(double base, double height) implements Shape {

    public Triangle {
        if (Double.isNaN(base) || base <= 0 || Double.isNaN(height) || height <= 0) {
            throw new IllegalArgumentException("Triangle base and height must be positive.");
        }
    }
}
