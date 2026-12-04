package com.shapeinvoice.service;

import com.shapeinvoice.model.Circle;
import com.shapeinvoice.model.Rectangle;
import com.shapeinvoice.model.Shape;
import com.shapeinvoice.model.Triangle;

public final class ShapeAreaCalculator {

    private ShapeAreaCalculator() {
    }

    public static double calculateArea(Shape shape) {
        if (shape == null) {
            throw new IllegalArgumentException("Shape must not be null.");
        }
        return switch (shape) {
            case Circle(double r) -> Math.PI * r * r;
            case Rectangle(double w, double h) -> w * h;
            case Triangle(double b, double h) -> 0.5 * b * h;
        };
    }

    public static String describe(Shape shape) {
        if (shape == null) {
            throw new IllegalArgumentException("Shape must not be null.");
        }
        return switch (shape) {
            case Circle(double r) -> String.format("Circle(r=%.2f) -> area = %.2f", r, calculateArea(shape));
            case Rectangle(double w, double h) ->
                    String.format("Rectangle(w=%.2f, h=%.2f) -> area = %.2f", w, h, calculateArea(shape));
            case Triangle(double b, double h) ->
                    String.format("Triangle(b=%.2f, h=%.2f) -> area = %.2f", b, h, calculateArea(shape));
        };
    }
}
