package com.shapeinvoice.model;

public record Rectangle(double width, double height) implements Shape {

    public Rectangle {
        if (Double.isNaN(width) || width <= 0 || Double.isNaN(height) || height <= 0) {
            throw new IllegalArgumentException("Rectangle width and height must be positive.");
        }
    }
}
