package com.shapeinvoice.model;

public record Circle(double radius) implements Shape {

    public Circle {
        if (Double.isNaN(radius) || radius <= 0) {
            throw new IllegalArgumentException("Circle radius must be positive.");
        }
    }
}
